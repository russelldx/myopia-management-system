package com.swpu.myopia_management.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.annotation.NeedVisionWarning;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.StudentMapper;
import com.swpu.myopia_management.mapper.PatientMapper;
import com.swpu.myopia_management.mapper.FollowupRecordMapper;
import com.swpu.myopia_management.model.dto.*;
import com.swpu.myopia_management.model.entity.*;
import com.swpu.myopia_management.model.vo.BaseUserVO;
import com.swpu.myopia_management.model.vo.StudentVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.StudentPagePrefix;
import com.swpu.myopia_management.service.*;
import com.swpu.myopia_management.util.ExcelUtil;
import com.swpu.myopia_management.util.SessionUtil;
import com.swpu.myopia_management.util.VisionScreeningUtil;
import com.swpu.myopia_management.util.RegionUtil;
import com.swpu.myopia_management.util.SmartDeleteUtil;
import io.netty.util.internal.StringUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 学生基本信息表服务实现类
 */
@Service
@Slf4j
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Autowired
    private ParentService parentService;
    @Autowired
    private PatientService patientService;
    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private InstitutionService institutionService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private PatientResearchGroupService patientResearchGroupService;

    @Override
    @NeedVisionWarning
    @Transactional(rollbackFor = Exception.class)
    public String createAndBindStudent(StudentCreateDTO createDTO) {
        // 检查用户是否已登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException("请先登录");
        }
        
        String phone = (String) StpUtil.getLoginId();
        User userInfo = (User) SessionUtil.getUserInfo();
        if(userInfo!=null&&userInfo.getAreaCode()!=null){
            //将家长的省份城市注入dto对象
            String[] provinceAndCity = RegionUtil.getProvinceAndCityNames(userInfo.getAreaCode());
            createDTO.setProvince(provinceAndCity[0]);
            createDTO.setCity(provinceAndCity[1]);
        }
        // 检查身份证号是否已存在
        LambdaQueryWrapper<Student> idCardQuery = new LambdaQueryWrapper<>();
        idCardQuery.eq(Student::getIdCard, createDTO.getIdCard());
        if (this.count(idCardQuery) > 0) {
            throw new BusinessException("该身份证号已存在");
        }
        // 创建新的学生记录
        Student student = new Student();
        if (!StringUtil.isNullOrEmpty(createDTO.getName())) {
            student.setName(createDTO.getName());
        }
        if (createDTO.getGender() != null) {
            student.setGender(createDTO.getGender());
        }
        if (!StringUtil.isNullOrEmpty(createDTO.getIdCard())) {
            student.setIdCard(createDTO.getIdCard());
        }
        if (!StringUtil.isNullOrEmpty(createDTO.getClassName())) {
            student.setClassName(createDTO.getClassName());
        }
        if (!StringUtil.isNullOrEmpty(createDTO.getSchoolId())) {
            student.setSchoolId(createDTO.getSchoolId());
        }
        if (!StringUtil.isNullOrEmpty(createDTO.getProvince())) {
            student.setProvince(createDTO.getProvince());
        }
        if (!StringUtil.isNullOrEmpty(createDTO.getCity())) {
            student.setCity(createDTO.getCity());
        }
        if (!StringUtil.isNullOrEmpty(createDTO.getParentName())) {
            student.setParentName(createDTO.getParentName());
        }
        student.setPhone(phone);

        // 处理出生日期
        if (createDTO.getBirthDate() != null && !createDTO.getBirthDate().trim().isEmpty()) {
            try {
                student.setBirthDate(LocalDate.parse(createDTO.getBirthDate()));
            } catch (Exception e) {
                log.warn("出生日期格式不正确: {}", createDTO.getBirthDate());
            }
        }
        
        // 保存学生信息
        this.save(student);
                
        // 创建对应的患者对象
        Patient patient = new Patient();
        patient.setParentId(((BaseUserVO) SessionUtil.getUserDetail()).getId());
        patient.setStudentId(student.getId());
        patient.setName(createDTO.getName());
        patient.setGender(createDTO.getGender());
        patient.setBirthDate(student.getBirthDate());
        patient.setIdCard(createDTO.getIdCard());
        patient.setSchoolId(createDTO.getSchoolId());
        patient.setClassName(createDTO.getClassName());
        patient.setRelationshipWithParent("子女"); // 默认关系
        patient.setStatus("正常"); // 设置状态为活跃
        patient.setIsWarning(0); // 初始未预警
        patient.setNeedWarning(0); // 初始不需要预警
        patient.setIsGlasses(0); // 初始未配镜
        patient.setDeleted(0); // 未删除
                
        patientService.save(patient);
        log.info("创建患者对象成功：患者 ID={}, 学生 ID={}, 姓名={}", patient.getId(), student.getId(), patient.getName());
                
        log.info("学生账号创建并绑定成功：手机号={}, 身份证号={}, 学生姓名={}", phone, createDTO.getIdCard(), createDTO.getName());
        return "学生账号创建并绑定成功";
    }


    @Override
    public StudentVO getStudentInfo(String id) {
        // 检查用户是否已登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException("请先登录");
        }
        
        Student student = this.getById(id);
        if (student == null) {
           String phone = (String) StpUtil.getLoginId();
           Parent parent = parentService.getParentByPhone(phone);
           initParentStudentSession( parent);
        }


        
        return convertToVO(student);
    }

    @Override
    public StudentVO getCurrentStudentInfo() {
        // 检查用户是否已登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException("请先登录");
        }

        String phone = (String) StpUtil.getLoginId();
        Parent parent = parentService.getParentByPhone(phone);
        initParentStudentSession( parent);




        return SessionUtil.getCurrentStudent();
    }

    @Override
    public List<StudentVO> getStudentList() {
        // 检查用户是否已登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException("请先登录");
        }
        
        String phone = (String) StpUtil.getLoginId();
        
        // 查询该手机号绑定的所有学生
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Student::getPhone, phone);
        List<Student> students = this.list(queryWrapper);
        
        return students.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public String switchStudent(String id) {
        // 检查用户是否已登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException("请先登录");
        }
        
        String phone = (String) StpUtil.getLoginId();
        
        // 验证该学生是否属于当前用户
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Student::getId, id)
                   .eq(Student::getPhone, phone);
        Student student = this.getOne(queryWrapper);
        
        if (student == null) {
            throw new BusinessException("无权切换到该学生");
        }
        
        // 获取家长信息
        String parentId = getParentIdByPhone(phone);
        if (parentId == null) {
            throw new BusinessException("家长信息不存在");
        }
        
        // 更新家长当前学生ID
        updateParentCurrentStudent(parentId, id);
        
        // 更新会话中的学生信息
        StudentVO studentVO = convertToVO(student);
        SessionUtil.setCurrentStudent(studentVO);
        
        log.info("切换学生成功: 家长手机号={}, 学生ID={}, 学生姓名={}", phone, id, student.getName());
        return "切换学生成功";
    }
    
    @Override
    public StudentVO initParentStudentSession(Parent parent) {
        if (parent == null) {
            throw new BusinessException("家长信息不存在");
        }
        
        String currentStudentId = parent.getCurrentStudentId();
        StudentVO studentVO = null;
        
        // 如果家长有设置当前学生ID，则使用该学生
        if (currentStudentId != null && !currentStudentId.isEmpty()) {
            Student student = this.getById(currentStudentId);
            if (student != null) {
                studentVO = convertToVO(student);
            }
        }
        
        // 如果没有设置或学生不存在，则使用第一个绑定的学生
        if (studentVO == null) {
            LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Student::getPhone, parent.getPhone())
                       .orderByAsc(Student::getCreatedAt)
                       .last("LIMIT 1");
            Student firstStudent = this.getOne(queryWrapper);
            
            if (firstStudent != null) {
                studentVO = convertToVO(firstStudent);
                // 更新家长的当前学生ID
                parent.setCurrentStudentId(firstStudent.getId());
                parentService.updateById(parent);
            }
        }
        
        // 存入会话
        if (studentVO != null) {
            SessionUtil.setCurrentStudent(studentVO);
        }
        
        return studentVO;
    }
    
    @Override
    public void updateParentCurrentStudent(String parentId, String studentId) {
        Parent parent = parentService.getById(parentId);
        if (parent != null) {
            parent.setCurrentStudentId(studentId);
            parentService.updateById(parent);
        }
    }
    
    @Override
    public String updateCurrentStudentInfo(StudentUpdateDTO studentUpdateDTO) {
        // 检查用户是否已登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException("请先登录");
        }
        
        // 获取会话中的当前学生信息
        StudentVO currentStudent = SessionUtil.getCurrentStudent();
        if (currentStudent == null) {
            throw new BusinessException("当前无学生信息，请先绑定学生");
        }

        
        // 获取当前登录用户的手机号
        String phone = (String) StpUtil.getLoginId();
        
        // 验证该学生是否属于当前用户
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Student::getId, currentStudent.getId())
                   .eq(Student::getPhone, phone);
        Student student = this.getOne(queryWrapper);
        
        if (student == null) {
            throw new BusinessException("无权修改该学生信息");
        }
        
        // 更新学生信息
        if (studentUpdateDTO.getName() != null) {
            student.setName(studentUpdateDTO.getName());
        }
        if (studentUpdateDTO.getGender() != null) {
            student.setGender(studentUpdateDTO.getGender());
        }
        if (studentUpdateDTO.getBirthDate() != null) {
            student.setBirthDate(LocalDate.parse(studentUpdateDTO.getBirthDate()));
        }
        if (studentUpdateDTO.getIdCard() != null) {
            student.setIdCard(studentUpdateDTO.getIdCard());
        }
        if (studentUpdateDTO.getClassName() != null) {
            student.setClassName(studentUpdateDTO.getClassName());
        }
        if (studentUpdateDTO.getSchoolId() != null) {
            student.setSchoolId(studentUpdateDTO.getSchoolId());
        }
        if (studentUpdateDTO.getProvince() != null) {
            student.setProvince(studentUpdateDTO.getProvince());
        }
        if (studentUpdateDTO.getCity() != null) {
            student.setCity(studentUpdateDTO.getCity());
        }
        if (studentUpdateDTO.getParentName() != null) {
            student.setParentName(studentUpdateDTO.getParentName());
        }

        if(studentUpdateDTO.getSchoolId() != null ){
            Institution school = institutionService.getById(studentUpdateDTO.getSchoolId());
            if(school != null){
                student.setSchoolName(school.getName()+"("+studentUpdateDTO.getCampus()+")");
            }
        }
        
        // 保存更新
        this.updateById(student);
                
        // 同步更新对应的患者对象同名字段
        updatePatientByStudent(student);
                
        // 更新会话中的学生信息
        StudentVO updatedStudentVO = convertToVO(student);
        SessionUtil.setCurrentStudent(updatedStudentVO);
                
        log.info("学生信息更新成功：学生 ID={}, 姓名={}", currentStudent.getId(), student.getName());
        return "学生信息更新成功";
    }
    
    /**
     * 根据学生对象更新患者对象同名字段
     */
    private void updatePatientByStudent(Student student) {
        // 查询对应的患者对象
        LambdaQueryWrapper<Patient> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Patient::getStudentId, student.getId());
        Patient patient = patientMapper.selectOne(queryWrapper);
        
        if (patient != null) {
            // 更新同名同义字段
            patient.setName(student.getName());
            patient.setGender(student.getGender());
            patient.setBirthDate(student.getBirthDate());
            patient.setIdCard(student.getIdCard());
            patient.setSchoolId(student.getSchoolId());
            patient.setClassName(student.getClassName());
            
            patientService.updateById(patient);
            log.info("同步更新患者对象成功：患者 ID={}, 学生 ID={}", patient.getId(), student.getId());
        } else {
            log.warn("未找到对应的患者对象，无法同步更新：学生 ID={}", student.getId());
        }
    }
    
    @Override
    @NeedVisionWarning
    public String importStudents(MultipartFile file) {
        // 检查文件
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        
        // 检查文件类型
        String fileName = file.getOriginalFilename();
        if (fileName == null || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls"))) {
            throw new BusinessException("只支持Excel文件格式(.xlsx, .xls)");
        }
        
        try {
            // 读取Excel文件
            List<StudentExcelImportDTO> studentList = ExcelUtil.readStudentExcel(file);
            
            // 数据验证
            List<String> validationErrors = ExcelUtil.validateStudentData(studentList);
            if (!validationErrors.isEmpty()) {
                StringBuilder errorMsg = new StringBuilder("数据验证失败:\n");
                validationErrors.forEach(error -> errorMsg.append(error).append("\n"));
                throw new BusinessException(errorMsg.toString());
            }
            
            // 处理导入数据
            int successCount = 0;
            int skipCount = 0;
            List<String> importErrors = new ArrayList<>();
            
            for (int i = 0; i < studentList.size(); i++) {
                StudentExcelImportDTO excelStudent = studentList.get(i);
                try {
                    // 处理单个学生数据
                    processStudentImport(excelStudent);
                    successCount++;
                } catch (Exception e) {
                    skipCount++;
                    importErrors.add("第" + (i + 2) + "行导入失败: " + e.getMessage());
                    log.error("导入学生数据失败: 第{}行, {}", i + 2, e.getMessage());
                }
            }
            
            // 返回导入结果
            StringBuilder result = new StringBuilder();
            result.append("导入完成!\n");
            result.append("成功导入: ").append(successCount).append("条\n");
            result.append("跳过: ").append(skipCount).append("条\n");
            
            if (!importErrors.isEmpty()) {
                result.append("\n导入错误详情:\n");
                importErrors.forEach(error -> result.append(error).append("\n"));
            }
            
            // 清除学生分页缓存
            if (successCount > 0) {
                redisService.deleteByPattern(StudentPagePrefix.STUDENT_PAGE);
                log.info("已清除学生分页缓存");
            }
            
            log.info("学生信息导入完成 - 成功: {}, 跳过: {}", successCount, skipCount);
            return result.toString();
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("导入学生信息失败", e);
            throw new BusinessException("导入失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理单个学生导入
     */
    private void processStudentImport(StudentExcelImportDTO excelStudent) {
        // 查找学校
        String schoolId = findSchool(excelStudent.getSchool(),
                                           excelStudent.getProvince());
        // 检查学生是否已存在
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Student::getIdCard, excelStudent.getIdCard());
        Student existingStudent = this.getOne(queryWrapper);
        
        if (existingStudent != null) {
            // 学生已存在，更新信息
            updateExistingStudent(existingStudent, excelStudent, schoolId);
        } else {
            // 创建新学生
            createNewStudent(excelStudent, schoolId);
        }
    }
    
    /**
     * 查找学校
     */
    private String findSchool(String schoolName, String province) {
        Institution school = institutionService.lambdaQuery()
                .eq(Institution::getName, schoolName)
                .eq(Institution::getType, "学校")  // 使用中文"学校"而非英文"school"
                .one();

        if(school == null){
            throw new BusinessException("学校不存在: " + schoolName + " (省份: " + province + ")");
        }
        return school.getId();
    }
    

    
    /**
     * 更新已存在的学生
     */
    private void updateExistingStudent(Student student, StudentExcelImportDTO excelStudent, String schoolId) {
        // 更新学生信息
        if (excelStudent.getName() != null) {
            student.setName(excelStudent.getName());
        }
        if (excelStudent.getGender() != null) {
            student.setGender(excelStudent.getGender());
        }
        if (excelStudent.getClassName() != null) {
            student.setClassName(excelStudent.getClassName());
        }
        if (schoolId != null) {
            student.setSchoolId(schoolId);
        }
        if (excelStudent.getProvince() != null) {
            student.setProvince(excelStudent.getProvince());
        }
        if (excelStudent.getCity() != null) {
            student.setCity(excelStudent.getCity());
        }
            
        this.updateById(student);
        log.info("更新学生信息：{}", student.getName());
    }
    
    /**
     * 创建新学生
     */
    private void createNewStudent(StudentExcelImportDTO excelStudent, String schoolId) {
        Student student = new Student();
        student.setName(excelStudent.getName());
        student.setGender(excelStudent.getGender());
        student.setIdCard(excelStudent.getIdCard());
        student.setClassName(excelStudent.getClassName());
        student.setSchoolId(schoolId);
        student.setParentName(excelStudent.getParentName());
        student.setPhone(excelStudent.getPhone());
        student.setProvince(excelStudent.getProvince());
        student.setCity(excelStudent.getCity());
        student.setSchoolName(excelStudent.getSchool()+"("+excelStudent.getCampus()+")");
        // 出生日期需要特殊处理
        if (excelStudent.getBirthDate() != null) {
            try {
                student.setBirthDate(LocalDate.parse(excelStudent.getBirthDate()));
            } catch (Exception e) {
                log.warn("出生日期格式不正确：{}", excelStudent.getBirthDate());
            }
        }
            
        this.save(student);
        log.info("创建新学生：{}", student.getName());
            
        // 同步创建患者对象
        Patient patient = new Patient();
        patient.setStudentId(student.getId());
        patient.setParentId(null); // 初筛阶段暂不关联家长
        patient.setName(student.getName());
        patient.setGender(student.getGender());
        patient.setBirthDate(student.getBirthDate());
        patient.setIdCard(student.getIdCard());
        patient.setSchoolId(student.getSchoolId());
        patient.setGrade("未知"); // 初筛数据中无年级信息
        patient.setClassName(student.getClassName());
        patient.setRelationshipWithParent("子女");
        patient.setStatus("正常");
            
        // 设置初筛视力检查数据（处理符号标识）
        patient.setLeftBareVision(VisionScreeningUtil.parseVisionValue(
            excelStudent.getLeftBareVision()
        ));
        patient.setLeftSphere(VisionScreeningUtil.parseVisionValue(
            excelStudent.getLeftSphere()
        ));
        patient.setLeftCylinder(VisionScreeningUtil.parseVisionValue(
            excelStudent.getLeftCylinder()
        ));
        patient.setLeftAxis(excelStudent.getLeftAxis());
                
        patient.setRightBareVision(VisionScreeningUtil.parseVisionValue(
            excelStudent.getRightBareVision()
        ));
        patient.setRightSphere(VisionScreeningUtil.parseVisionValue(
            excelStudent.getRightSphere()
        ));
        patient.setRightCylinder(VisionScreeningUtil.parseVisionValue(
            excelStudent.getRightCylinder()
        ));
        patient.setRightAxis(excelStudent.getRightAxis());
            
        // 设置是否需要预警
        boolean needWarning = false;
        if (patient.getLeftBareVision() != null && patient.getLeftBareVision().compareTo(new BigDecimal("5.0")) < 0) {
            needWarning = true;
        }
        if (patient.getRightBareVision() != null && patient.getRightBareVision().compareTo(new BigDecimal("5.0")) < 0) {
            needWarning = true;
        }
        patient.setNeedWarning(needWarning ? 1 : 0);
        patientService.save(patient);
        log.info("为学生 [{}] 同步创建了患者对象", student.getName());
            
    
        }

    

    
    /**
     * 根据手机号获取家长ID
     */
    private String getParentIdByPhone(String phone) {
        LambdaQueryWrapper<Parent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Parent::getPhone, phone);
        Parent parent = parentService.getOne(queryWrapper);
        return parent != null ? parent.getId() : null;
    }
    
    /**
     * 将Student实体转换为StudentVO
     */
    private StudentVO convertToVO(Student student) {
        StudentVO vo = new StudentVO();
        BeanUtils.copyProperties(student, vo);
        if (student.getSchoolId() != null&&vo.getSchoolName() == null) {
            Institution school = institutionService.getById(student.getSchoolId());
            if (school != null) {
                vo.setSchoolName(school.getName());
            }
        }
        // 从患者表里获取左右眼数据
        LambdaQueryWrapper<Patient> patientQuery = new LambdaQueryWrapper<>();
        patientQuery.eq(Patient::getStudentId, student.getId());
        Patient patient = patientMapper.selectOne(patientQuery);
        //获取家长信息
        Parent parent = parentService.getParentByPhone(student.getPhone());
        vo.setParentName(parent != null ? parent.getName() : null);
        student.setParentName(parent != null ? parent.getId() : null);
        studentMapper.updateById(student);
        if (patient != null) {
            patient.setParentId(parent != null ? parent.getId() : null);
            patientService.updateById(patient);
            vo.setPatientId(patient.getId());
            // 从 Patient 实体中提取左右眼视力数据（直接返回 BigDecimal）
            vo.setLeftBareVision(patient.getLeftBareVision());
            vo.setLeftBareVisionSign(patient.getLeftBareVisionSign());
            vo.setLeftSphere(patient.getLeftSphere());
            vo.setLeftCylinder(patient.getLeftCylinder());
            vo.setLeftAxis(patient.getLeftAxis());
                    
            vo.setRightBareVision(patient.getRightBareVision());
            vo.setRightBareVisionSign(patient.getRightBareVisionSign());
            vo.setRightSphere(patient.getRightSphere());
            vo.setRightCylinder(patient.getRightCylinder());
            vo.setRightAxis(patient.getRightAxis());
                    
            // 根据视力筛查标准生成左右眼风险提示
            vo.setLeftWarningRisk(VisionScreeningUtil.getDetailedRiskAssessment(
                patient.getLeftBareVision(),
                patient.getLeftSphere(),
                patient.getLeftCylinder()
            ));
                    
            vo.setRightWarningRisk(VisionScreeningUtil.getDetailedRiskAssessment(
                patient.getRightBareVision(),
                patient.getRightSphere(),
                patient.getRightCylinder()
            ));
        }
        
        // 获取患者的研究分组列表
        if (patient != null) {
            try {
                var groupsVO = patientResearchGroupService.getPatientResearchGroups(patient.getId());
                if (groupsVO != null && groupsVO.getResearchGroupNames() != null && !groupsVO.getResearchGroupNames().isEmpty()) {
                    vo.setResearchGroupNames(groupsVO.getResearchGroupNames());
                } else {
                    // 如果没有分组，设置首个为“未分组”
                    vo.setResearchGroupNames(List.of("未分组"));
                }
            } catch (Exception e) {
                log.warn("获取患者 {} 的研究分组失败", patient.getId(), e);
                vo.setResearchGroupNames(List.of("未分组"));
            }
        } else {
            // 如果没有患者信息，也设置为“未分组”
            vo.setResearchGroupNames(List.of("未分组"));
        }
        
        return vo;
    }
    
    @Override
    public IPage<StudentVO> pageStudents(StudentQueryDTO queryDTO) {
        // 生成缓存 Key（基于查询条件的 JSON）
        String cacheKey = JSONUtil.toJsonStr(queryDTO);
        
        // 先尝试从缓存获取
        IPage<StudentVO> cachedResult = redisService.get(StudentPagePrefix.STUDENT_PAGE, cacheKey, IPage.class);
        if (cachedResult != null) {
            log.info("从缓存中获取学生分页数据：{}", cacheKey);
            return cachedResult;
        }
        
        log.info("从数据库中查询学生分页数据：{}", cacheKey);
        // 构建分页对象
        Page<Student> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        // 构建查询条件
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        
        // 条件查询
        if (queryDTO.getName() != null && !queryDTO.getName().trim().isEmpty()) {
            queryWrapper.like(Student::getName, queryDTO.getName().trim());
        }
        if (queryDTO.getGender() != null && !queryDTO.getGender().trim().isEmpty()) {
            queryWrapper.eq(Student::getGender, queryDTO.getGender().trim());
        }
        if (queryDTO.getIdCard() != null && !queryDTO.getIdCard().trim().isEmpty()) {
            queryWrapper.like(Student::getIdCard, queryDTO.getIdCard().trim());
        }
        if (queryDTO.getClassName() != null && !queryDTO.getClassName().trim().isEmpty()) {
            queryWrapper.like(Student::getClassName, queryDTO.getClassName().trim());
        }
        if (queryDTO.getSchoolId() != null && !queryDTO.getSchoolId().trim().isEmpty()) {
            queryWrapper.eq(Student::getSchoolId, queryDTO.getSchoolId().trim());
        }
        if (queryDTO.getParentName() != null && !queryDTO.getParentName().trim().isEmpty()) {
            queryWrapper.like(Student::getParentName, queryDTO.getParentName().trim());
        }
        if (queryDTO.getParentPhone() != null && !queryDTO.getParentPhone().trim().isEmpty()) {
            queryWrapper.like(Student::getPhone, queryDTO.getParentPhone().trim());
        }
        if (queryDTO.getProvince() != null && !queryDTO.getProvince().trim().isEmpty()) {
            queryWrapper.like(Student::getProvince, queryDTO.getProvince().trim());
        }
        if (queryDTO.getCity() != null && !queryDTO.getCity().trim().isEmpty()) {
            queryWrapper.like(Student::getCity, queryDTO.getCity().trim());
        }
        
        // 按区域代码查询（超级管理员可选填，区域管理员自动填充）
        if (queryDTO.getAreaCode() != null && !queryDTO.getAreaCode().trim().isEmpty()) {
            // 通过区域代码获取城市名进行匹配
            RegionUtil.RegionInfo region = RegionUtil.getByCode(queryDTO.getAreaCode());
            if (region != null) {
                String cityName = region.getName();
                // 判断是省级还是市级
                if (region.getParentCode() == null) {
                    // 省级，匹配省份字段
                    queryWrapper.eq(Student::getProvince, cityName);
                } else {
                    // 市级，匹配城市字段
                    queryWrapper.eq(Student::getCity, cityName);
                }
            }
        }
        
        // 时间范围查询
        if (queryDTO.getCreateTimeStart() != null && !queryDTO.getCreateTimeStart().trim().isEmpty()) {
            try {
                queryWrapper.ge(Student::getCreatedAt, LocalDateTime.parse(queryDTO.getCreateTimeStart().trim()));
            } catch (Exception e) {
                log.warn("创建时间开始格式不正确: {}", queryDTO.getCreateTimeStart());
            }
        }
        if (queryDTO.getCreateTimeEnd() != null && !queryDTO.getCreateTimeEnd().trim().isEmpty()) {
            try {
                queryWrapper.le(Student::getCreatedAt, LocalDateTime.parse(queryDTO.getCreateTimeEnd().trim()));
            } catch (Exception e) {
                log.warn("创建时间结束格式不正确: {}", queryDTO.getCreateTimeEnd());
            }
        }

        //剔除逻辑删除的
        queryWrapper.eq(Student::getDeleted, 0);
        
        // 排序
        queryWrapper.orderByDesc(Student::getCreatedAt);
        
        // 执行分页查询
        IPage<Student> studentPage = this.page(page, queryWrapper);
        
        // 转换为VO对象
        IPage<StudentVO> resultPage = studentPage.convert(this::convertToVO);
        
        log.info("学生信息分页查询完成，共查询到{}条记录", resultPage.getTotal());
        
        // 存入缓存
        redisService.set(StudentPagePrefix.STUDENT_PAGE, cacheKey, resultPage);
        log.info("学生分页数据已存入缓存：{}", cacheKey);
        
        return resultPage;
    }
    
    @Override
    public void downloadImportTemplate(HttpServletResponse response) {
        try {
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-Disposition", "attachment; filename=student_import_template.xlsx");
            
            // 创建模板数据
            List<StudentExcelImportDTO> templateData = new ArrayList<>();
            StudentExcelImportDTO template = new StudentExcelImportDTO();
            template.setName("张三");
            template.setGender("男");
            template.setBirthDate("2010-01-01");
            template.setIdCard("110101201001011234");
            template.setClassName("三年级一班");
            template.setSchool("北京市第一小学");
            template.setParentName("张父");
            template.setPhone("13800138000");
            template.setProvince("北京市");
            template.setCity("北京市");
            template.setAge(10);
            template.setCampus("北京校区");
            
            // 写入Excel
            EasyExcel.write(response.getOutputStream(), StudentExcelImportDTO.class)
                    .sheet("学生信息导入模板")
                    .doWrite(templateData);
                    
            log.info("学生信息导入模板下载成功");
        } catch (Exception e) {
            log.error("下载导入模板失败", e);
            throw new BusinessException("下载模板失败：" + e.getMessage());
        }
    }
    
    @Override
    public String createStudent(StudentAdminCreateDTO createDTO) {
        // 验证身份证号是否已存在
        LambdaQueryWrapper<Student> idCardQuery = new LambdaQueryWrapper<>();
        idCardQuery.eq(Student::getIdCard, createDTO.getIdCard());
        if (this.count(idCardQuery) > 0) {
            throw new BusinessException("该身份证号已存在");
        }
        
        // 创建学生记录
        Student student = new Student();
        BeanUtils.copyProperties(createDTO, student);
        student.setSchoolId(createDTO.getSchoolId());
        if (createDTO.getCity() != null) {
            student.setCity(createDTO.getCity());
        }
        if (createDTO.getProvince() != null) {
            student.setProvince(createDTO.getProvince());
        }
        student.setSchoolName(institutionService.getById(createDTO.getSchoolId()).getName()+"("+createDTO.getCampus()+")");
        // 处理出生日期
        if (createDTO.getBirthDate() != null && !createDTO.getBirthDate().trim().isEmpty()) {
            try {
                student.setBirthDate(LocalDate.parse(createDTO.getBirthDate()));
            } catch (Exception e) {
                log.warn("出生日期格式不正确：{}", createDTO.getBirthDate());
            }
        }
        
        // 保存学生基本信息
        this.save(student);
        
        // 如果包含视力数据，创建 Patient 记录
        if (createDTO.getLeftBareVision() != null || createDTO.getRightBareVision() != null) {
            createPatientRecord(student, createDTO);
        }
        
        // 清理学生分页缓存（删除所有匹配前缀的 key）
        redisService.deleteByPattern(StudentPagePrefix.STUDENT_PAGE);
        
        log.info("管理员手动新增学生成功：学生 ID={}, 姓名={}", student.getId(), student.getName());
        return "学生信息新增成功";
    }
    
    @Override
    public String updateStudent(StudentAdminUpdateDTO updateDTO) {
        // 验证学生是否存在
        Student student = this.getById(updateDTO.getId());
        if (student == null) {
            throw new BusinessException("学生信息不存在");
        }
        
        // 选择性更新学生基本信息（只更新非空字段）
        if (updateDTO.getProvince() != null) {
            student.setProvince(updateDTO.getProvince());
        }
        if (updateDTO.getCity() != null) {
            student.setCity(updateDTO.getCity());
        }
        if (updateDTO.getSchoolId() != null) {
            student.setSchoolId(updateDTO.getSchoolId());
        }
        if (updateDTO.getName() != null) {
            student.setName(updateDTO.getName());
        }
        if (updateDTO.getGender() != null) {
            student.setGender(updateDTO.getGender());
        }
        if (updateDTO.getClassName() != null) {
            student.setClassName(updateDTO.getClassName());
        }
        if (updateDTO.getIdCard() != null) {
            student.setIdCard(updateDTO.getIdCard());
        }
        if (updateDTO.getBirthDate() != null && !updateDTO.getBirthDate().trim().isEmpty()) {
            try {
                student.setBirthDate(LocalDate.parse(updateDTO.getBirthDate()));
            } catch (Exception e) {
                log.warn("出生日期格式不正确：{}", updateDTO.getBirthDate());
            }
        }
        if (updateDTO.getParentName() != null) {
            student.setParentName(updateDTO.getParentName());
        }
        if (updateDTO.getPhone() != null) {
            student.setPhone(updateDTO.getPhone());
        }
        if(updateDTO.getSchoolId() != null){
            student.setSchoolId(updateDTO.getSchoolId());
        }
        if(updateDTO.getCampus() != null){
            student.setSchoolName(institutionService.getById(updateDTO.getSchoolId()).getName()+"("+updateDTO.getCampus()+")");
        }
        
        // 保存更新
        this.updateById(student);
        
        // 如果包含视力数据，更新或创建 Patient 记录
        updateOrCreatePatientRecord(student, updateDTO);
        // 清理学生分页缓存（删除所有匹配前缀的 key）
        redisService.deleteByPattern(StudentPagePrefix.STUDENT_PAGE);
        
        log.info("管理员修改学生信息成功：学生 ID={}, 姓名={}", student.getId(), student.getName());
        return "学生信息修改成功";
    }
    
    /**
     * 创建 Patient 记录（包含视力数据和预警信息）
     */
    private void createPatientRecord(Student student, StudentAdminCreateDTO createDTO) {
        Patient patient = new Patient();
        patient.setStudentId(student.getId());
        patient.setParentId(getParentIdByPhone(createDTO.getPhone()));
        patient.setName(student.getName());
        patient.setGender(student.getGender());
        patient.setBirthDate(student.getBirthDate());
        patient.setSchoolId(student.getSchoolId());
        patient.setClassName(student.getClassName());
        
        // 设置左右眼视力数据（直接赋值 BigDecimal）
        patient.setLeftBareVision(createDTO.getLeftBareVision());
        patient.setLeftSphere(createDTO.getLeftSphere());
        patient.setLeftCylinder(createDTO.getLeftCylinder());
        patient.setLeftAxis(createDTO.getLeftAxis());
        
        patient.setRightBareVision(createDTO.getRightBareVision());
        patient.setRightSphere(createDTO.getRightSphere());
        patient.setRightCylinder(createDTO.getRightCylinder());
        patient.setRightAxis(createDTO.getRightAxis());

        patientService.save(patient);
    }
    
    /**
     * 更新或创建 Patient 记录（只更新非空字段）
     */
    private void updateOrCreatePatientRecord(Student student, StudentAdminUpdateDTO updateDTO) {
        LambdaQueryWrapper<Patient> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Patient::getStudentId, student.getId());
        Patient patient = patientMapper.selectOne(queryWrapper);
        
        if (patient == null) {
            // Patient 记录不存在，创建新的
            createPatientRecord(student, convertToUpdateDTO(updateDTO));
        } else {
            // 更新现有 Patient 记录（只更新非空字段）
            if (updateDTO.getLeftBareVision() != null) {
                patient.setLeftBareVision(updateDTO.getLeftBareVision());
            }
            if (updateDTO.getLeftSphere() != null) {
                patient.setLeftSphere(updateDTO.getLeftSphere());
            }
            if (updateDTO.getLeftCylinder() != null) {
                patient.setLeftCylinder(updateDTO.getLeftCylinder());
            }
            if (updateDTO.getLeftAxis() != null) {
                patient.setLeftAxis(updateDTO.getLeftAxis());
            }
            
            if (updateDTO.getRightBareVision() != null) {
                patient.setRightBareVision(updateDTO.getRightBareVision());
            }
            if (updateDTO.getRightSphere() != null) {
                patient.setRightSphere(updateDTO.getRightSphere());
            }
            if (updateDTO.getRightCylinder() != null) {
                patient.setRightCylinder(updateDTO.getRightCylinder());
            }
            if (updateDTO.getRightAxis() != null) {
                patient.setRightAxis(updateDTO.getRightAxis());
            }
            if(updateDTO.getLeftBareVisionSign() != null){
                patient.setLeftBareVisionSign(updateDTO.getLeftBareVisionSign());
            }
            if(updateDTO.getRightBareVisionSign() != null){
                patient.setRightBareVisionSign(updateDTO.getRightBareVisionSign());
            }
            patientService.updateById(patient);
        }
    }
    
    /**
     * 将 UpdateDTO 转换为 CreateDTO（用于创建 Patient 记录）
     */
    private StudentAdminCreateDTO convertToUpdateDTO(StudentAdminUpdateDTO updateDTO) {
        StudentAdminCreateDTO createDTO = new StudentAdminCreateDTO();
        BeanUtils.copyProperties(updateDTO, createDTO);
        createDTO.setPhone(updateDTO.getPhone());
        return createDTO;
    }

    @Override
    public String deleteStudent(String studentId) {
        // 验证学生是否存在
        Student student = this.getById(studentId);
        if (student == null) {
            throw new BusinessException("学生信息不存在");
        }
        
        log.info("开始删除学生信息：学生 ID={}, 姓名={}", studentId, student.getName());
        
        try {
            // 1. 查询该学生关联的患者对象
            LambdaQueryWrapper<Patient> patientQuery = new LambdaQueryWrapper<>();
            patientQuery.eq(Patient::getStudentId, studentId);
            Patient patient = patientMapper.selectOne(patientQuery);
            
            if (patient != null) {
                String patientId = patient.getId();
                log.info("找到关联患者对象：患者 ID={}", patientId);
                //逻辑删除
                patient.setDeleted(1);
                patientService.updateById(patient);
                log.info("患者对象已删除：患者 ID={}", patientId);
            }
            
            // 2. 使用智能删除处理学生表（基于 id_card 的联合唯一索引）
            SmartDeleteUtil.deleteStudent(student.getIdCard(), studentId);
            log.info("学生对象已删除（智能删除）：学生 ID={}, 身份证号={}", studentId, student.getIdCard());
            
            // 3. 清理缓存
            redisService.deleteByPattern(StudentPagePrefix.STUDENT_PAGE);
            log.info("学生分页缓存已清理");
            
            return "学生信息删除成功，同时清理了历史已删除数据";
            
        } catch (Exception e) {
            log.error("删除学生信息失败：学生 ID={}, 错误信息={}", studentId, e.getMessage(), e);
            throw new BusinessException("删除学生信息失败：" + e.getMessage());
        }
    }

    @Override
    public String batchDeleteStudents(java.util.List<String> studentIds) {
        if (studentIds == null || studentIds.isEmpty()) {
            throw new BusinessException("学生ID列表不能为空");
        }

        log.info("批量删除学生请求，数量：{}", studentIds.size());
        
        // 1. 批量查询所有学生
        List<Student> students = this.listByIds(studentIds);
        if (students.isEmpty()) {
            return "批量删除失败，所有学生ID均不存在";
        }
        
        // 2. 找出存在的和不存在的ID
        java.util.Set<String> existingIds = students.stream()
                .map(Student::getId)
                .collect(java.util.stream.Collectors.toSet());
        
        int failCount = 0;
        StringBuilder errorMsg = new StringBuilder();
        
        for (String studentId : studentIds) {
            if (!existingIds.contains(studentId)) {
                failCount++;
                errorMsg.append(String.format("学生ID %s 不存在；", studentId));
            }
        }
        
        // 3. 批量处理关联的患者对象（批量查询+批量更新）
        List<String> allStudentIds = students.stream().map(Student::getId).collect(java.util.stream.Collectors.toList());
        
        // 批量查询所有关联的患者
        LambdaQueryWrapper<Patient> patientQuery = new LambdaQueryWrapper<>();
        patientQuery.in(Patient::getStudentId, allStudentIds);
        List<Patient> patients = patientMapper.selectList(patientQuery);
        
        log.info("批量查询到关联患者数量：{}", patients.size());
        
        // 批量逻辑删除患者
        if (!patients.isEmpty()) {
            List<String> patientIdsToUpdate = patients.stream()
                    .map(Patient::getId)
                    .collect(java.util.stream.Collectors.toList());
            
            Patient updateEntity = new Patient();
            updateEntity.setDeleted(1);
            
            LambdaQueryWrapper<Patient> updateWrapper = new LambdaQueryWrapper<>();
            updateWrapper.in(Patient::getId, patientIdsToUpdate);
            
            int updatedCount = patientMapper.update(updateEntity, updateWrapper);
            log.info("批量逻辑删除患者成功，数量：{}", updatedCount);
        }
        
        // 4. 批量智能删除学生表
        int successCount = 0;
        try {
            List<String> idCards = students.stream().map(Student::getIdCard).collect(java.util.stream.Collectors.toList());
            List<String> studentIdsToDelete = students.stream().map(Student::getId).toList();
            SmartDeleteUtil.batchDeleteStudents(idCards, studentIdsToDelete);
            successCount = studentIds.size();
            log.info("学生批量智能删除成功，数量：{}", successCount);
        } catch (Exception e) {
            failCount += students.size();
            errorMsg.append("批量删除学生失败：").append(e.getMessage());
            log.error("批量删除学生异常", e);
        }
        
        // 5. 清理缓存
        redisService.deleteByPattern(StudentPagePrefix.STUDENT_PAGE);
        log.info("学生分页缓存已清理");
        
        // 6. 构建返回消息
        String resultMsg;
        if (failCount == 0) {
            resultMsg = String.format("批量删除成功，共删除 %d 个学生", successCount);
        } else if (successCount == 0) {
            resultMsg = String.format("批量删除失败，共 %d 个学生删除失败。错误信息：%s", failCount, errorMsg.toString());
        } else {
            resultMsg = String.format("批量删除完成，成功 %d 个，失败 %d 个。错误信息：%s", successCount, failCount, errorMsg.toString());
        }
        
        log.info(resultMsg);
        return resultMsg;
    }

}