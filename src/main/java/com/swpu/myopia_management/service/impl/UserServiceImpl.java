package com.swpu.myopia_management.service.impl;

import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.AppointmentScheduleMapper;
import com.swpu.myopia_management.mapper.NewsArticleMapper;
import com.swpu.myopia_management.mapper.UserMapper;
import com.swpu.myopia_management.model.dto.*;
import com.swpu.myopia_management.model.entity.*;
import com.swpu.myopia_management.model.vo.LoginResponse;
import com.swpu.myopia_management.model.vo.WeChatLoginResponse;
import com.swpu.myopia_management.model.vo.UserPageVO;
import com.swpu.myopia_management.model.vo.BaseUserVO;
import com.swpu.myopia_management.model.vo.ParentUserVO;
import com.swpu.myopia_management.model.vo.DoctorUserVO;
import com.swpu.myopia_management.model.vo.AdminUserVO;
import com.swpu.myopia_management.model.vo.DashboardStatisticsVO;
import com.swpu.myopia_management.util.RegionUtil;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.DashboardStatisticsPrefix;
import com.swpu.myopia_management.redis.key.UserPagePrefix;
import com.swpu.myopia_management.redis.key.VerificationCodeKey;
import com.swpu.myopia_management.service.*;
import com.swpu.myopia_management.service.IWeChatService;
import com.swpu.myopia_management.util.AliyunSmsUtil;
import com.swpu.myopia_management.util.SessionUtil;
import com.swpu.myopia_management.util.SmartDeleteUtil;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cn.hutool.core.bean.BeanUtil.copyProperties;

/**
 * 用户表（统一认证）服务实现类
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private AliyunSmsUtil aliyunSmsUtil;

    @Autowired
    private RedisService redisService;

    @Autowired
    private ParentService parentService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private StudentService studentService;
    @Autowired
    private InstitutionService institutionService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private IWeChatService weChatService;

    @Autowired
    private AppointmentScheduleMapper appointmentScheduleMapper;

    @Autowired
    private NewsArticleMapper newsArticleMapper;

    @Autowired
    private FileStorageService fileStorageService;


    @Value("${dromara.x-file-storage.default-platform}")
    private String platform;


    @Override
    public String resetPassword(ForgotPasswordRequest request) {
        String phone = request.getPhone();
        String verificationCode = request.getVerificationCode();
        String newPassword = request.getNewPassword();

        // 验证验证码
        String storedCode = redisService.get(VerificationCodeKey.FORGOT_PASSWORD_CODE, phone, String.class);
        if (storedCode == null || !storedCode.equals(verificationCode)) {
            throw new BusinessException("验证码错误或已过期");
        }

        // 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, phone);
        User user = this.getOne(queryWrapper);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 加密新密码
        String encryptedPassword = BCrypt.hashpw(newPassword);

        // 更新密码
        user.setPassword(encryptedPassword);
        this.updateById(user);

        // 删除验证码
        redisService.delete(VerificationCodeKey.FORGOT_PASSWORD_CODE, phone);

        log.info("密码重置成功: 手机号={}", phone);
        return "密码重置成功";
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        String phone = loginRequest.getPhone();
        String password = loginRequest.getPassword();
        String verificationCode = loginRequest.getVerificationCode();
        Integer port = loginRequest.getPort();
        // 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, phone);
        User user = this.getOne(queryWrapper);
        if (user == null) {
            // 只有家长端（端口 1）允许自动注册
            if (port == 1) {
                // 自动注册账号
                user = register(phone, password);
            } else {
                // 其他端口账号不存在，返回错误提示
                throw new BusinessException("账号不存在，请联系对应区域管理员或超管");
            }
        } else {
            // 首先验证验证码（如果是验证码登录）
            if (verificationCode != null && !verificationCode.trim().isEmpty()) {
                // 验证码登录
                String storedCode = redisService.get(VerificationCodeKey.LOGIN_CODE, phone, String.class);
                if (storedCode == null || !storedCode.equals(verificationCode)) {
                    throw new BusinessException("验证码错误或已过期");
                }
                // 删除已使用的验证码
                redisService.delete(VerificationCodeKey.LOGIN_CODE, phone);
            } else {
                // 密码登录
                if (password == null || password.trim().isEmpty()) {
                    throw new BusinessException("密码不能为空");
                }
                // 验证密码
                if (!BCrypt.checkpw(password, user.getPassword())) {
                    throw new BusinessException("密码错误");
                }
            }
        }

        // 验证身份是否和端口匹配
        if (!user.getUserDetailType().equals(getUserTypeByPort(port))) {
            throw new BusinessException("该账号已在他端注册");
        }

        // 异步更新登录信息（提升响应速度）
        final String userId = user.getId();
        asyncUpdateLoginInfo(userId);

        // 生成并返回 Token
        StpUtil.login(phone); // 使用手机号作为登录 ID
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        LoginResponse response = new LoginResponse();
        response.setToken(tokenInfo.getTokenValue());
        String message = "登录成功";
        response.setMessage(message);
        //缓存预热
        getUserDetail();
        getUserInfo();
        SessionUtil.setUserRole(user.getRole());
        log.info("用户登录成功：手机号={}", phone);

        return response;
    }

    private String getUserTypeByPort(Integer port) {
        return switch (port) {
            case 1 -> UserType.PARENT;
            case 2 -> UserType.DOCTOR;
            case 3 -> UserType.ADMIN;
            default -> throw new BusinessException("端口错误");
        };
    }

    /**
     * 获取用户的实际角色（用于权限控制）
     * @param user 用户信息
     * @param port 登录端口
     * @return 实际角色标识
     */
    private String getActualRole(User user, Integer port) {
        // 只有管理员端口需要特殊处理
        if (port != 3) {
            return getUserTypeByPort(port);
        }

        // 查询管理员详情，判断是否为区域管理员
        Admin admin = adminService.getById(user.getUserDetailId());
        if (admin.getRole() != null && admin.getRole().equalsIgnoreCase("area_admin")) {
            // 区域管理员使用 area_admin 角色
            return UserType.AREA_ADMIN;
        }

        // 超级管理员使用默认的 admin 角色
        return UserType.ADMIN;
    }

    private User register(String phone, String password) {
        User user = new User();
        user.setPhone(phone);
        if(password == null || password.trim().isEmpty()){
            password = "123456";
        }
        user.setPassword(BCrypt.hashpw(password));
        String userDetailId = createUserDetail(phone);
        user.setUserDetailType(UserType.PARENT);
        user.setRole(UserType.PARENT);
        user.setUserDetailId(userDetailId);
        user.setStatus("正常");
        user.setLoginCount(0);
        this.save(user);
        return user;
    }

    /**
     * 根据端口类型获取用户类型
     */
    private String getUserTypeWithWeChat(Integer port) {
        // 微信登录只适用于家长端
        if (port != 1) {
            throw new BusinessException("微信登录仅支持家长端");
        }
        return UserType.PARENT;
    }

    /**
     * 根据端口类型创建对应的用户详情记录
     */
    private String createUserDetail(String phone) {
                // 创建家长记录
                Parent parent = new Parent();
                parent.setPhone(phone);
                parent.setName("家长_" + phone.substring(phone.length() - 4)); // 默认姓名
                parent.setStatus("正常");
                parentService.save(parent);
               return parent.getId();
    }

    @Override
    public String sendCode(String phone, Integer type) {
        // 生成随机验证码
        String code = RandomUtil.randomNumbers(6);

        switch (type) {
            case 1:
                redisService.set(VerificationCodeKey.LOGIN_CODE, phone, code);
                break;
            case 2:
                redisService.set(VerificationCodeKey.FORGOT_PASSWORD_CODE, phone, code);
                break;
            default:
                throw new BusinessException("验证码类型错误");
        }
        // 发送短信验证码
        boolean success = aliyunSmsUtil.sendVerificationCode(phone, code);
        if (success) {
            log.info("发送验证码成功: 手机号={}", phone);
            return "验证码已发送";
        } else {
            log.error("发送验证码失败: 手机号={}", phone);
            throw new BusinessException("验证码发送失败");
        }
    }

    @Override
    public BaseUserVO getUserDetail() {
        String phone = StpUtil.getLoginIdAsString();

        // 先查询用户信息
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null || user.getUserDetailType() == null) {
            return null;
        }


        // 根据用户类型调用对应的 Service 获取详情
        BaseUserVO userDetail = switch (user.getUserDetailType().toLowerCase()) {
            case UserType.PARENT -> parentService.getUserDetailByPhone(phone);
            case UserType.DOCTOR -> doctorService.getUserDetailByPhone(phone);
            case UserType.ADMIN -> adminService.getUserDetailByPhone(phone);
            default -> null;
        };
        if(userDetail == null){
            return null;
        }
        userDetail.setAreaCode(user.getAreaCode());
        if(user.getAreaCode() != null){
            // 使用新方法获取省名和市名
            String[] regionNames = RegionUtil.getProvinceAndCityNames(user.getAreaCode());
            userDetail.setProvinceName(regionNames[0]);
            userDetail.setCityName(regionNames[1]);
            // 保留旧字段的兼容性
            userDetail.setAreaName(RegionUtil.getRegionName(user.getAreaCode()));
        }
        userDetail.setLastLoginTime(user.getLastLoginTime());
        // 存入会话
        SessionUtil.setUserDetail(userDetail);

        // 如果是家长，初始化学生会话
        if (UserType.PARENT.equals(user.getUserDetailType()) && userDetail != null) {
            Parent parent = BeanUtil.copyProperties(userDetail, Parent.class);
            studentService.initParentStudentSession(parent);
        }

        return userDetail;
    }


    @Override
    public BaseUserVO getUserDetailById(String id) {
        // 先查询用户信息，获取用户类型
        User user = this.getById(id);
        if (user == null || user.getUserDetailType() == null) {
            return null;
        }

        // 根据用户类型查询对应的详情 VO
        return switch (user.getUserDetailType().toLowerCase()) {
            case UserType.PARENT -> createParentUserVO(user);
            case UserType.DOCTOR -> createDoctorUserVO(user);
            case UserType.ADMIN -> createAdminUserVO(user);
            default -> null;
        };
    }

    @Override
    public User getUserInfo() {
        String phone = StpUtil.getLoginIdAsString();
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) {
            return null;
        }
        user.setPassword(null);

        // 存入会话
        SessionUtil.setUserInfo(user);
        return user;
    }

    /**
     * 创建家长用户 VO
     */
    private ParentUserVO createParentUserVO(User user) {
        Parent parent = parentService.getById(user.getUserDetailId());
        if (parent == null) {
            return null;
        }

        ParentUserVO vo = new ParentUserVO();
        vo.setId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setName(parent.getName());
        vo.setGender(parent.getGender());
        vo.setIdCard(parent.getIdCard());
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setAreaCode(user.getAreaCode());

        // 设置区域名称 - 新版分省市字段
        if (user.getAreaCode() != null && !user.getAreaCode().trim().isEmpty()) {
            String[] regionNames = RegionUtil.getProvinceAndCityNames(user.getAreaCode());
            vo.setProvinceName(regionNames[0]);
            vo.setCityName(regionNames[1]);
            // 保留旧字段的兼容性
            vo.setAreaName(RegionUtil.getRegionName(user.getAreaCode()));
        }

        // 家长特有字段
        vo.setEmergencyContact(parent.getEmergencyContact());
        vo.setEmergencyPhone(parent.getEmergencyPhone());
        vo.setAddress(parent.getAddress());
        vo.setAvatarUrl(parent.getAvatarUrl());
        vo.setEmail(parent.getEmail());
        vo.setBirthDate(parent.getBirthDate());

        return vo;
    }

    /**
     * 创建医生用户 VO
     */
    private com.swpu.myopia_management.model.vo.DoctorUserVO createDoctorUserVO(User user) {
        Doctor doctor = doctorService.getById(user.getUserDetailId());
        if (doctor == null) {
            return null;
        }

        DoctorUserVO vo = new DoctorUserVO();
        vo.setId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setName(doctor.getName());
        vo.setGender(doctor.getGender());
        vo.setIdCard(doctor.getIdCard());
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setAreaCode(user.getAreaCode());

        // 设置区域名称 - 新版分省市字段
        if (user.getAreaCode() != null && !user.getAreaCode().trim().isEmpty()) {
            String[] regionNames = RegionUtil.getProvinceAndCityNames(user.getAreaCode());
            vo.setProvinceName(regionNames[0]);
            vo.setCityName(regionNames[1]);
            // 保留旧字段的兼容性
            vo.setAreaName(RegionUtil.getRegionName(user.getAreaCode()));
        }

        // 医生特有字段
        vo.setInstitutionId(doctor.getInstitutionId());

        String institutionName = null;
        if (doctor.getInstitutionId() != null && !doctor.getInstitutionId().trim().isEmpty()) {
            Institution institution = institutionService.getById(doctor.getInstitutionId());
            if (institution != null) {
                institutionName = institution.getName();
            }
        }
        vo.setInstitutionName(institutionName != null ? institutionName : "未知机构");
        vo.setTitle(doctor.getTitle());
        vo.setSpecialty(doctor.getSpecialty());
        vo.setLicenseNumber(doctor.getLicenseNumber());
        vo.setDepartment(doctor.getDepartment());
        vo.setWorkYears(doctor.getWorkYears());
        vo.setIntroduction(doctor.getIntroduction());

        return vo;
    }

    /**
     * 创建管理员用户 VO
     */
    private com.swpu.myopia_management.model.vo.AdminUserVO createAdminUserVO(User user) {
        Admin admin = adminService.getById(user.getUserDetailId());
        if (admin == null) {
            return null;
        }

        AdminUserVO vo = new AdminUserVO();
        vo.setId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setName(admin.getName());
        vo.setGender(admin.getGender());
        vo.setIdCard(admin.getIdCard());
        vo.setStatus(user.getStatus());

        // 管理员特有字段
        String institutionName = null;
        if (admin.getInstitutionId() != null && !admin.getInstitutionId().trim().isEmpty()) {
            Institution institution = institutionService.getById(admin.getInstitutionId());
            if (institution != null) {
                institutionName = institution.getName();
            }
        }
        vo.setInstitutionName(institutionName != null ? institutionName : "未知机构");
        vo.setRole(admin.getRole());
        vo.setLastLoginTime(user.getLastLoginTime());
        if(UserType.AREA_ADMIN.equals(user.getRole())){
            vo.setManageAreaCode(admin.getAreaCode());
            // 设置管理区域的省名和市名
            String[] regionNames = RegionUtil.getProvinceAndCityNames(admin.getAreaCode());
            vo.setProvinceName(regionNames[0]);
            vo.setCityName(regionNames[1]);
            vo.setManageAreaName(RegionUtil.getRegionName(admin.getAreaCode()));
        }


        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateUserDetail(UserUpdateDTO updateDTO) {
        // 获取当前登录用户信息
        User currentUser = (User) SessionUtil.getUserInfo();
        if (currentUser == null) {
            currentUser = getUserInfo();
        }
        if(!UserType.ADMIN.equals(currentUser.getRole()) && !UserType.AREA_ADMIN.equals(currentUser.getRole())) {
            updateDTO.setId(currentUser.getId());
        }
        User user = this.getById(updateDTO.getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 区域管理员权限验证
        if (UserType.AREA_ADMIN.equals(currentUser.getRole())) {
            // 区域管理员只能修改自己区域的用户
            if (!currentUser.getAreaCode().equals(user.getAreaCode())) {
                throw new BusinessException("区域管理员只能修改自己区域的用户");
            }

            // 区域管理员不能修改管理员账号
            if (UserType.ADMIN.equals(user.getRole()) || UserType.AREA_ADMIN.equals(user.getRole())) {
                throw new BusinessException("区域管理员无权修改管理员账号");
            }

            // 区域管理员不能修改用户的区域代码
            if (updateDTO.getBaseInfo() != null && updateDTO.getBaseInfo().getAreaCode() != null &&
                !updateDTO.getBaseInfo().getAreaCode().isEmpty() &&
                !currentUser.getAreaCode().equals(updateDTO.getBaseInfo().getAreaCode())) {
                throw new BusinessException("区域管理员无权修改用户所属区域");
            }
        }

        //密码和手机号更新
        UserUpdateDTO.BaseInfo baseInfo = updateDTO.getBaseInfo();
        if (baseInfo != null) {
            if (baseInfo.getPassword() != null&& !baseInfo.getPassword().isEmpty()) {
                user.setPassword(BCrypt.hashpw(baseInfo.getPassword()));
            }
            if (baseInfo.getPhone() != null && !baseInfo.getPhone().isEmpty()) {
                user.setPhone(baseInfo.getPhone());
            }
            if(baseInfo.getAreaCode() != null && !baseInfo.getAreaCode().isEmpty()) {
                RegionUtil.RegionInfo region = RegionUtil.getByCode(baseInfo.getAreaCode());
                if (region == null) {
                    throw new BusinessException("区域代码错误");
                }
                user.setAreaCode(baseInfo.getAreaCode());
            }
            this.updateById(user);
        }
        updateDTO.setId(user.getUserDetailId());
        //用户详情更新
        String result = switch (updateDTO.getUserType().toLowerCase()) {
            case UserType.PARENT -> updateParentInfo(updateDTO);
            case UserType.DOCTOR -> updateDoctorInfo(updateDTO);
            case UserType.ADMIN,UserType.AREA_ADMIN -> updateAdminInfo(updateDTO);
            default -> throw new BusinessException("不支持的用户类型：" + updateDTO.getUserType());
        };

        // 清理用户分页缓存（删除所有匹配前缀的 key）
        redisService.deleteByPattern(UserPagePrefix.USER_PAGE);

        // 清除当前用户的 TokenSession 缓存
        if (updateDTO.getId() != null) {
            SessionUtil.clearAllUserInfo();
            log.info("已清除用户 TokenSession 缓存: userId={}", updateDTO.getId());
        }

        return result;
    }

    private String updateParentInfo(UserUpdateDTO updateDTO) {
        com.swpu.myopia_management.model.entity.Parent parent = parentService.getById(updateDTO.getId());
        if (parent == null) {
            throw new BusinessException("家长信息不存在");
        }

        // 获取公共基础信息和扩展信息
        UserUpdateDTO.BaseInfo baseInfo = updateDTO.getBaseInfo();
        UserUpdateDTO.ParentExtension parentExt = updateDTO.getParentExtension();

        // 检查手机号是否变更
        String oldPhone = parent.getPhone();
        String newPhone = null;
        if (baseInfo != null && baseInfo.getPhone() != null && !baseInfo.getPhone().isEmpty()) {
            newPhone = baseInfo.getPhone();
        }

        // 更新家长信息（只更新非空字段）
        if (baseInfo != null) {
            if (baseInfo.getName() != null && !baseInfo.getName().isEmpty()) parent.setName(baseInfo.getName());
            if (baseInfo.getIdCard() != null && !baseInfo.getIdCard().isEmpty()) parent.setIdCard(baseInfo.getIdCard());
            if (baseInfo.getGender() != null && !baseInfo.getGender().isEmpty()) parent.setGender(baseInfo.getGender());
            if (newPhone != null) parent.setPhone(newPhone);
            if (baseInfo.getStatus() != null && !baseInfo.getStatus().isEmpty()) parent.setStatus(baseInfo.getStatus());
        }

        // 更新家长特有字段
        if (parentExt != null) {
            if (parentExt.getBirthDate() != null) {
                parent.setBirthDate(parentExt.getBirthDate());
            }
            if (parentExt.getEmail() != null && !parentExt.getEmail().isEmpty()) parent.setEmail(parentExt.getEmail());
            if (parentExt.getEmergencyContact() != null && !parentExt.getEmergencyContact().isEmpty())
                parent.setEmergencyContact(parentExt.getEmergencyContact());
            if (parentExt.getEmergencyPhone() != null && !parentExt.getEmergencyPhone().isEmpty())
                parent.setEmergencyPhone(parentExt.getEmergencyPhone());
            if (parentExt.getAddress() != null && !parentExt.getAddress().isEmpty())
                parent.setAddress(parentExt.getAddress());
        }

        parentService.updateById(parent);

        // 如果手机号变更，同步更新所有绑定学生的手机号
        if (newPhone != null && !newPhone.equals(oldPhone)) {
            syncUpdateStudentPhone(oldPhone, newPhone);
        }

        log.info("家长信息更新成功：家长 ID={}", updateDTO.getId());


        return "家长信息更新成功";
    }

    /**
     * 同步更新所有绑定学生的手机号
     * @param oldPhone 旧手机号
     * @param newPhone 新手机号
     */
    private void syncUpdateStudentPhone(String oldPhone, String newPhone) {
        if (oldPhone == null || newPhone == null) {
            return;
        }

        // 查询所有使用该手机号的学生
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Student::getPhone, oldPhone);
        List<Student> students = studentService.list(queryWrapper);

        if (!students.isEmpty()) {
            log.info("检测到手机号变更：{} -> {}，开始同步更新 {} 个学生的手机号", oldPhone, newPhone, students.size());

            // 批量更新学生手机号
            for (Student student : students) {
                student.setPhone(newPhone);
            }
            studentService.updateBatchById(students);

            log.info("手机号同步更新完成，共更新 {} 个学生", students.size());
        }
    }



    private String updateDoctorInfo(UserUpdateDTO updateDTO) {
        com.swpu.myopia_management.model.entity.Doctor doctor = doctorService.getById(updateDTO.getId());
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        // 获取公共基础信息和扩展信息
        UserUpdateDTO.BaseInfo baseInfo = updateDTO.getBaseInfo();
        UserUpdateDTO.DoctorExtension doctorExt = updateDTO.getDoctorExtension();

        // 更新医生信息（只更新非空字段）
        if (baseInfo != null) {
            if (baseInfo.getName() != null && !baseInfo.getName().isEmpty()) doctor.setName(baseInfo.getName());
            if (baseInfo.getIdCard() != null && !baseInfo.getIdCard().isEmpty()) doctor.setIdCard(baseInfo.getIdCard());
            if (baseInfo.getGender() != null && !baseInfo.getGender().isEmpty()) doctor.setGender(baseInfo.getGender());
            if (baseInfo.getPhone() != null && !baseInfo.getPhone().isEmpty()) doctor.setPhone(baseInfo.getPhone());
            if (baseInfo.getStatus() != null && !baseInfo.getStatus().isEmpty()) doctor.setStatus(baseInfo.getStatus());
        }

        // 更新医生特有字段
        if (doctorExt != null) {
            if (doctorExt.getTitle() != null && !doctorExt.getTitle().isEmpty()) doctor.setTitle(doctorExt.getTitle());
            if (doctorExt.getSpecialty() != null && !doctorExt.getSpecialty().isEmpty())
                doctor.setSpecialty(doctorExt.getSpecialty());
            if (doctorExt.getLicenseNumber() != null && !doctorExt.getLicenseNumber().isEmpty())
                doctor.setLicenseNumber(doctorExt.getLicenseNumber());
            if (doctorExt.getDepartment() != null && !doctorExt.getDepartment().isEmpty())
                doctor.setDepartment(doctorExt.getDepartment());
            if (doctorExt.getWorkYears() != null) doctor.setWorkYears(doctorExt.getWorkYears());
            if (doctorExt.getIntroduction() != null && !doctorExt.getIntroduction().isEmpty())
                doctor.setIntroduction(doctorExt.getIntroduction());
            if (doctorExt.getInstitutionId() != null && !doctorExt.getInstitutionId().isEmpty())
                doctor.setInstitutionId(doctorExt.getInstitutionId());
        }

        doctorService.updateById(doctor);
        log.info("医生信息更新成功：医生 ID={}", updateDTO.getId());
        return "医生信息更新成功";
    }

    private String updateAdminInfo(UserUpdateDTO updateDTO) {
        com.swpu.myopia_management.model.entity.Admin admin = adminService.getById(updateDTO.getId());
        if (admin == null) {
            throw new BusinessException("管理员信息不存在");
        }

        // 获取公共基础信息和扩展信息
        UserUpdateDTO.BaseInfo baseInfo = updateDTO.getBaseInfo();
        UserUpdateDTO.AdminExtension adminExt = updateDTO.getAdminExtension();

        // 更新管理员信息（只更新非空字段）
        if (baseInfo != null) {
            if (baseInfo.getName() != null && !baseInfo.getName().isEmpty()) admin.setName(baseInfo.getName());
            if (baseInfo.getIdCard() != null && !baseInfo.getIdCard().isEmpty()) admin.setIdCard(baseInfo.getIdCard());
            if (baseInfo.getGender() != null && !baseInfo.getGender().isEmpty()) admin.setGender(baseInfo.getGender());
            if (baseInfo.getPhone() != null && !baseInfo.getPhone().isEmpty()) admin.setPhone(baseInfo.getPhone());
            if (baseInfo.getStatus() != null && !baseInfo.getStatus().isEmpty()) admin.setStatus(baseInfo.getStatus());
        }

        // 更新管理员特有字段
        if (adminExt != null) {
            if (adminExt.getInstitutionId() != null) admin.setInstitutionId(adminExt.getInstitutionId());
            if (adminExt.getRole() != null && !adminExt.getRole().isEmpty()) admin.setRole(adminExt.getRole());
            if(adminExt.getManageAreaCode() != null && !adminExt.getManageAreaCode().isEmpty()) admin.setAreaCode(adminExt.getManageAreaCode());

        }

        adminService.updateById(admin);
        log.info("管理员信息更新成功：管理员 ID={}", updateDTO.getId());
        return "管理员信息更新成功";
    }

    /**
     * 检查用户是否需要完善信息
     */
    private boolean checkNeedCompleteInfo(User user) {
        if (user.getLoginCount() != null && user.getLoginCount() <= 1) {
            // 首次登录，检查用户详情是否完整
            Object userDetail = getUserDetail();
            if (userDetail != null) {
                return switch (user.getRole()) {
                    case UserType.PARENT ->
                            isParentInfoIncomplete((com.swpu.myopia_management.model.entity.Parent) userDetail);
                    case UserType.DOCTOR ->
                            isDoctorInfoIncomplete((com.swpu.myopia_management.model.entity.Doctor) userDetail);
                    case UserType.ADMIN ->
                            isAdminInfoIncomplete((com.swpu.myopia_management.model.entity.Admin) userDetail);
                    default -> false;
                };
            }
        }
        return false;
    }

    private boolean isParentInfoIncomplete(com.swpu.myopia_management.model.entity.Parent parent) {
        return parent.getName() == null || parent.getName().startsWith("家长_") ||
                parent.getIdCard() == null || parent.getIdCard().trim().isEmpty();
    }

    private boolean isDoctorInfoIncomplete(com.swpu.myopia_management.model.entity.Doctor doctor) {
        return doctor.getName() == null || doctor.getName().startsWith("医生_") ||
                doctor.getIdCard() == null || doctor.getIdCard().trim().isEmpty() ||
                doctor.getInstitutionId() == null || doctor.getInstitutionId().trim().isEmpty();
    }

    private boolean isAdminInfoIncomplete(com.swpu.myopia_management.model.entity.Admin admin) {
        return admin.getName() == null || admin.getName().startsWith("管理员_") ||
                admin.getIdCard() == null || admin.getIdCard().trim().isEmpty();
    }

    /**
     * 通过手机号获取用户类型
     */
    private String getUserTypeByPhone(String phone) {
        return Stream.of(parentService, doctorService, adminService)
                .map(service -> service.getUserTypeByPhone(phone))
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    /**
     * 分页查询用户
     *
     * @param queryDTO 查询条件
     * @return 用户分页结果
     */
    @Override
    public IPage<UserPageVO> getUserPage(UserPageQueryDTO queryDTO) {
        // 生成缓存 Key（基于查询条件的 JSON）
        String cacheKey = JSONUtil.toJsonStr(queryDTO);

        // 先尝试从缓存获取
        IPage<UserPageVO> cachedResult = redisService.get(UserPagePrefix.USER_PAGE, cacheKey, IPage.class);
        if (cachedResult != null) {
            log.info("从缓存中获取用户分页数据：{}", cacheKey);
            return cachedResult;
        }

        log.info("从数据库中查询用户分页数据：{}", cacheKey);
        // 构建分页对象
        Page<User> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();

        // 按手机号查询
        if (queryDTO.getPhone() != null && !queryDTO.getPhone().trim().isEmpty()) {
            queryWrapper.like(User::getPhone, queryDTO.getPhone());
        }

        // 按身份类型查询
        if (queryDTO.getUserType() != null && !queryDTO.getUserType().trim().isEmpty()) {
            queryWrapper.eq(User::getRole, queryDTO.getUserType());
        }

        // 按状态查询
        if (queryDTO.getStatus() != null && !queryDTO.getStatus().trim().isEmpty()) {
            queryWrapper.eq(User::getStatus, queryDTO.getStatus());
        }

        // 按区域代码查询（超级管理员可选填，区域管理员自动填充）
        if (queryDTO.getAreaCode() != null && !queryDTO.getAreaCode().trim().isEmpty()) {
            queryWrapper.eq(User::getAreaCode, queryDTO.getAreaCode());
        }

        // 按创建时间降序排列
        queryWrapper.orderByDesc(User::getCreatedAt);

        //过滤已删除的用户
        queryWrapper.eq(User::getDeleted, 0);

        // 执行分页查询
        IPage<User> userPage = this.page(page, queryWrapper);

        // 转换为 VO 对象
        Page<UserPageVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());

        // 转换数据
        voPage.setRecords(userPage.getRecords().stream().map(user -> {
            UserPageVO vo = new UserPageVO();
            vo.setId(user.getId());
            vo.setStatus(user.getStatus());
            vo.setPhone(user.getPhone());
            vo.setCreatedAt(user.getCreatedAt());
            vo.setUpdatedAt(user.getUpdatedAt());
            vo.setUserType(user.getRole());
            // 根据用户类型获取对应详情信息
            setUserDetailInfo(user, vo);
            return vo;
        }).filter(userPageVO -> {
            if (queryDTO.getName() == null || queryDTO.getName().trim().isEmpty()) {
                return true;
            }
            if (userPageVO.getName().contains(queryDTO.getName())) {
                return true;
            } else {
                return false;
            }
        }).toList());
        //按名字过滤

        // 存入缓存
        redisService.set(UserPagePrefix.USER_PAGE, cacheKey, voPage);
        log.info("用户分页数据已存入缓存：{}", cacheKey);

        return voPage;
    }

    /**
     * 设置用户详情信息
     */
    private void setUserDetailInfo(User user, UserPageVO vo) {
        if (user.getUserDetailType() == null) return;

        switch (user.getUserDetailType().toLowerCase()) {
            case UserType.PARENT -> {
                Parent parent = parentService.getById(user.getUserDetailId());
                if (parent != null) {
                    vo.setName(parent.getName());
                    vo.setGender(parent.getGender());
                }
            }
            case UserType.DOCTOR -> {
                Doctor doctor = doctorService.getById(user.getUserDetailId());
                if (doctor != null) {
                    vo.setName(doctor.getName());
                    vo.setGender(doctor.getGender());

                }
            }
            case UserType.ADMIN -> {
                Admin admin = adminService.getById(user.getUserDetailId());
                if (admin != null) {
                    vo.setName(admin.getName());
                    vo.setGender(admin.getGender());

                }
            }
        }
    }

    /**
     * 添加新用户
     *
     * @param userAddDTO 用户添加 DTO
     * @return 添加结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addUser(UserAddDTO userAddDTO) {
        // 获取当前登录用户信息
        User currentUser = (User) SessionUtil.getUserInfo();
        if (currentUser == null) {
            throw new BusinessException("请先获取用户当前登录信息");
        }

        // 区域管理员权限验证
        if (UserType.AREA_ADMIN.equals(currentUser.getRole())) {
            // 区域管理员只能添加自己区域的用户
            if (userAddDTO.getAreaCode() == null || userAddDTO.getAreaCode().trim().isEmpty()) {
                throw new BusinessException("区域管理员必须指定所属区域");
            }

            // 验证区域代码是否匹配
            if (!currentUser.getAreaCode().equals(userAddDTO.getAreaCode())) {
                throw new BusinessException("区域管理员只能添加自己区域的用户");
            }

            // 区域管理员不能新增管理员
            if (UserType.ADMIN.equals(userAddDTO.getUserType()) || UserType.AREA_ADMIN.equals(userAddDTO.getUserType())) {
                throw new BusinessException("区域管理员无权新增管理员账号");
            }
        }

        // 检查手机号是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, userAddDTO.getPhone());
        if (this.count(queryWrapper) > 0) {
            throw new BusinessException("手机号已存在");
        }

        // 创建用户基本信息
        User user = new User();
        user.setPhone(userAddDTO.getPhone());
        user.setPassword(BCrypt.hashpw(userAddDTO.getPassword()));
        user.setUserDetailType(getUserDetailTypeByUserType(userAddDTO.getUserType()));
        user.setRole(userAddDTO.getUserType());
        user.setStatus("正常");
        user.setLoginCount(0);

        // 设置区域代码（管理员和用户需要）
        if (userAddDTO.getAreaCode() != null && !userAddDTO.getAreaCode().trim().isEmpty()) {
            user.setAreaCode(userAddDTO.getAreaCode());
        }

        // 根据用户类型创建对应的详情记录
        String userDetailId = createUserDetailRecord(userAddDTO);
        user.setUserDetailId(userDetailId);

        // 保存用户
        this.save(user);

        // 清理用户分页缓存（删除所有匹配前缀的 key）
        redisService.deleteByPattern(UserPagePrefix.USER_PAGE);

        log.info("添加新用户成功：phone={}, type={}", userAddDTO.getPhone(), userAddDTO.getUserType());
        return "用户添加成功";
    }

    private String getUserDetailTypeByUserType(@NotBlank(message = "身份类型不能为空") String userType) {
        return switch (userType.toLowerCase()) {
            case UserType.ADMIN, UserType.AREA_ADMIN -> UserType.ADMIN;
            case UserType.DOCTOR -> UserType.DOCTOR;
            case UserType.PARENT -> UserType.PARENT;
            default -> throw new BusinessException("不支持的用户类型: " + userType);
        };
    }

    /**
     * 创建用户详情记录
     */
    private String createUserDetailRecord(UserAddDTO userAddDTO) {
        return switch (userAddDTO.getUserType()) {
            case UserType.ADMIN,UserType.AREA_ADMIN -> {
                Admin admin = new Admin();
                admin.setName(userAddDTO.getName());
                admin.setPhone(userAddDTO.getPhone());
                admin.setGender(userAddDTO.getGender());
                admin.setIdCard(userAddDTO.getIdCard());
                admin.setInstitutionId(userAddDTO.getInstitutionId());
                admin.setAreaCode(userAddDTO.getManagerAreaCode());
                // 如果有 areaCode，则为区域管理员，否则为超级管理员
                if (userAddDTO.getUserType().equals(UserType.AREA_ADMIN)) {
                    admin.setRole("area_admin");
                } else {
                    admin.setRole("admin");
                }
                admin.setStatus("正常");
                adminService.save(admin);
                yield admin.getId();
            }
            case UserType.DOCTOR -> {
                Doctor doctor = new Doctor();
                doctor.setName(userAddDTO.getName());
                doctor.setPhone(userAddDTO.getPhone());
                doctor.setGender(userAddDTO.getGender());
                doctor.setIdCard(userAddDTO.getIdCard());
                doctor.setInstitutionId(userAddDTO.getInstitutionId());
                doctor.setStatus("正常");
                doctorService.save(doctor);
                yield doctor.getId();
            }
            case UserType.PARENT -> {
                Parent parent = new Parent();
                parent.setName(userAddDTO.getName());
                parent.setPhone(userAddDTO.getPhone());
                parent.setGender(userAddDTO.getGender());
                parent.setIdCard(userAddDTO.getIdCard());
                parent.setStatus("正常");
                parentService.save(parent);
                yield parent.getId();
            }
            default -> throw new BusinessException("不支持的用户类型: " + userAddDTO.getUserType());
        };
    }

    @Override
    public WeChatLoginResponse wechatLogin(WeChatLoginRequestDTO weChatLoginRequest) {
        String code = weChatLoginRequest.getCode();
        String phoneCode = weChatLoginRequest.getPhoneCode();
        Integer port = weChatLoginRequest.getPort();

        // 1. 通过微信授权码获取用户信息
        WeChatUserInfoDTO weChatUserInfo = weChatService.getWeChatUserInfo(code);

        // 2. 如果提供了手机号 code，尝试获取手机号
        if (phoneCode != null && !phoneCode.isEmpty()) {
            String phoneNumber = weChatService.getWeChatPhoneNumber(phoneCode);
            weChatUserInfo.setPhone(phoneNumber);
            log.info("获取到微信用户手机号：{}", phoneNumber);
        }

        // 3. 查询是否已存在该微信用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getWechatOpenId, weChatUserInfo.getOpenId());
        User existingUser = this.getOne(queryWrapper);

        if (existingUser != null) {
            // 已存在该微信用户，直接登录
            return handleExistingWeChatUser(existingUser, port, weChatUserInfo);
        } else {
            // 新微信用户，创建账号
            return handleNewWeChatUser(weChatUserInfo, weChatLoginRequest, port);
        }
    }

    @Override
    public String bindPhoneToWeChat(BindPhoneRequestDTO request) {
        String phone = request.getPhone();
        String verificationCode = request.getCode();
        Long userId = request.getUserId();

        // 验证验证码
        String storedCode = redisService.get(VerificationCodeKey.LOGIN_CODE, phone, String.class);
        if (storedCode == null || !storedCode.equals(verificationCode)) {
            throw new BusinessException("验证码错误或已过期");
        }

        // 获取用户
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查手机号是否已被其他用户绑定
        LambdaQueryWrapper<User> phoneQuery = new LambdaQueryWrapper<>();
        phoneQuery.eq(User::getPhone, phone);
        User phoneUser = this.getOne(phoneQuery);

        if (phoneUser != null && !phoneUser.getId().equals(user.getId())) {
            throw new BusinessException("该手机号已被其他用户绑定");
        }

        // 绑定手机号
        user.setPhone(phone);
        this.updateById(user);

        // 删除已使用的验证码
        redisService.delete(VerificationCodeKey.LOGIN_CODE, phone);

        log.info("微信用户绑定手机号成功: userId={}, phone={}", user.getId(), phone);
        return "手机号绑定成功";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String deleteUser(String id) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        SmartDeleteUtil.deleteUser(user.getPhone(), user.getWechatOpenId(), id);

        switch (user.getUserDetailType()) {
            case UserType.ADMIN -> {
                SmartDeleteUtil.deleteAdmin(user.getPhone(), user.getUserDetailId());
                log.info("管理员详情已智能删除：adminId={}", user.getUserDetailId());
            }
            case UserType.DOCTOR -> {
                SmartDeleteUtil.deleteDoctor(user.getPhone(), user.getUserDetailId());
                log.info("医生详情已智能删除：doctorId={}", user.getUserDetailId());
            }
            case UserType.PARENT -> {
                SmartDeleteUtil.deleteParent(user.getPhone(), user.getUserDetailId());
                log.info("家长详情已智能删除：parentId={}", user.getUserDetailId());
            }
        }

        // 清理用户分页缓存（删除所有匹配前缀的 key）
        redisService.deleteByPattern(UserPagePrefix.USER_PAGE);
        log.info("删除用户成功：id={}", id);
        return "用户删除成功，同时清理了历史已删除数据";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String batchDeleteUsers(java.util.List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("用户ID列表不能为空");
        }

        log.info("批量删除用户请求，数量：{}", ids.size());
        
        // 1. 批量查询所有用户
        List<User> users = this.listByIds(ids);
        if (users.isEmpty()) {
            return "批量删除失败，所有用户ID均不存在";
        }
        
        // 2. 找出存在的和不存在的ID
        java.util.Set<String> existingIds = users.stream()
                .map(User::getId)
                .collect(java.util.stream.Collectors.toSet());
        
        int failCount = 0;
        StringBuilder errorMsg = new StringBuilder();
        
        for (String id : ids) {
            if (!existingIds.contains(id)) {
                failCount++;
                errorMsg.append(String.format("用户ID %s 不存在；", id));
            }
        }
        
        // 3. 批量执行逻辑删除
        int successCount = 0;
        List<String> phones = users.stream().map(User::getPhone).collect(java.util.stream.Collectors.toList());
        List<String> wechatOpenIds = users.stream().map(User::getWechatOpenId).collect(java.util.stream.Collectors.toList());
        List<String> userIds = users.stream().map(User::getId).collect(java.util.stream.Collectors.toList());
        
        try {
            SmartDeleteUtil.batchDeleteUsers(phones, wechatOpenIds, userIds);
            
            // 按类型分组批量删除详情表
            List<String> adminPhones = new java.util.ArrayList<>();
            List<String> adminIds = new java.util.ArrayList<>();
            List<String> doctorPhones = new java.util.ArrayList<>();
            List<String> doctorIds = new java.util.ArrayList<>();
            List<String> parentPhones = new java.util.ArrayList<>();
            List<String> parentIds = new java.util.ArrayList<>();
            
            for (User user : users) {
                switch (user.getUserDetailType()) {
                    case UserType.ADMIN -> {
                        adminPhones.add(user.getPhone());
                        adminIds.add(user.getUserDetailId());
                    }
                    case UserType.DOCTOR -> {
                        doctorPhones.add(user.getPhone());
                        doctorIds.add(user.getUserDetailId());
                    }
                    case UserType.PARENT -> {
                        parentPhones.add(user.getPhone());
                        parentIds.add(user.getUserDetailId());
                    }
                }
            }
            
            // 批量删除各类型详情表
            if (!adminPhones.isEmpty()) {
                SmartDeleteUtil.batchDeleteAdmins(adminPhones, adminIds);
                log.info("管理员详情已批量删除：数量={}", adminIds.size());
            }
            if (!doctorPhones.isEmpty()) {
                SmartDeleteUtil.batchDeleteDoctors(doctorPhones, doctorIds);
                log.info("医生详情已批量删除：数量={}", doctorIds.size());
            }
            if (!parentPhones.isEmpty()) {
                SmartDeleteUtil.batchDeleteParents(parentPhones, parentIds);
                log.info("家长详情已批量删除：数量={}", parentIds.size());
            }
            
            successCount = userIds.size();
        } catch (Exception e) {
            failCount = userIds.size();
            errorMsg.append("批量删除用户失败：").append(e.getMessage());
            log.error("批量删除用户异常", e);
        }
        
        // 5. 清理缓存
        redisService.deleteByPattern(UserPagePrefix.USER_PAGE);
        
        // 6. 构建返回消息
        String resultMsg;
        if (failCount == 0) {
            resultMsg = String.format("批量删除成功，共删除 %d 个用户", successCount);
        } else if (successCount == 0) {
            resultMsg = String.format("批量删除失败，共 %d 个用户删除失败。错误信息：%s", failCount, errorMsg.toString());
        } else {
            resultMsg = String.format("批量删除完成，成功 %d 个，失败 %d 个。错误信息：%s", successCount, failCount, errorMsg.toString());
        }
        
        log.info(resultMsg);
        return resultMsg;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateUserDetailCurrent(UserUpdateDTO updateDTO) {
       String result = updateUserDetail(updateDTO);
        SessionUtil.clearAllUserInfo();
        return result;
    }

    /**
     * 处理已存在的微信用户登录
     */
    private WeChatLoginResponse handleExistingWeChatUser(User user, Integer port, WeChatUserInfoDTO weChatUserInfo) {
        // 如果微信返回了手机号，更新用户的手机号
        if (weChatUserInfo.getPhone() != null && !weChatUserInfo.getPhone().isEmpty()) {
            String newPhone = weChatUserInfo.getPhone();
            String oldPhone = user.getPhone();

            // 检查该手机号是否已被其他用户使用
            LambdaQueryWrapper<User> phoneQuery = new LambdaQueryWrapper<>();
            phoneQuery.eq(User::getPhone, newPhone);
            User phoneUser = this.getOne(phoneQuery);

            if (phoneUser == null || phoneUser.getId().equals(user.getId())) {
                // 手机号未被使用或就是当前用户，更新
                user.setPhone(newPhone);
                this.updateById(user);
                log.info("更新微信用户手机号：userId={}, phone={}", user.getId(), newPhone);

                // 如果是家长用户，同步更新绑定的学生手机号
                if (UserType.PARENT.equals(user.getUserDetailType()) && oldPhone != null && !oldPhone.isEmpty()) {
                    syncUpdateStudentPhone(oldPhone, newPhone);
                }
            } else {
                log.warn("微信手机号 {} 已被其他用户使用：userId={}", newPhone, phoneUser.getId());
            }
        }

        // 检查是否需要绑定手机号
        if (StringUtils.isBlank(user.getPhone())) {
            // 需要绑定手机号
            return WeChatLoginResponse.needBindPhone(
                    Long.valueOf(user.getId()),
                    port
            );
        }

        // 验证端口类型是否匹配
        String userType = getUserTypeWithWeChat(port);
        if (!user.getUserDetailType().equals(userType)) {
            throw new BusinessException("该微信账号已在他端注册");
        }

        // 更新登录信息
        user.setLastLoginTime(LocalDateTime.now());
        if (user.getLoginCount() == null) {
            user.setLoginCount(1);
        } else {
            user.setLoginCount(user.getLoginCount() + 1);
        }
        this.updateById(user);

        // 生成 Token
        StpUtil.login(user.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        WeChatLoginResponse response = new WeChatLoginResponse();
        response.setToken(tokenInfo.getTokenValue());
        response.setMessage("微信登录成功");
        response.setNeedBindPhone(false);
        SessionUtil.setUserRole(userType);

        log.info("微信用户登录成功：userId={}, openId={}, port={}",
                user.getId(), user.getWechatOpenId(), port);

        return response;
    }

    /**
     * 处理新微信用户注册
     */
    private WeChatLoginResponse handleNewWeChatUser(WeChatUserInfoDTO weChatUserInfo,
                                                    WeChatLoginRequestDTO loginRequest,
                                                    Integer port) {
        User user = new User();
        user.setWechatOpenId(weChatUserInfo.getOpenId());
        user.setWechatUnionId(weChatUserInfo.getUnionId());
        user.setWechatGender(weChatUserInfo.getGender());

        // 如果获取到了手机号，直接使用
        if (weChatUserInfo.getPhone() != null && !weChatUserInfo.getPhone().isEmpty()) {
            user.setPhone(weChatUserInfo.getPhone());
            log.info("新微信用户注册，使用微信手机号：{}", weChatUserInfo.getPhone());
        }

        Parent parent = new Parent();
        parent.setName("家长_" + weChatUserInfo.getOpenId()); // 默认姓名
        parent.setStatus("正常");
        parentService.save(parent);
        String userDetailId = parent.getId();
        String userType = getUserTypeWithWeChat(port);
        user.setUserDetailType(userType);
        user.setRole(userType);
        user.setUserDetailId(userDetailId);
        user.setStatus("normal");
        user.setLoginCount(1);
        this.save(user);

        // 如果没有手机号，返回需要绑定手机号的响应；否则直接登录成功
        if (user.getPhone() == null || user.getPhone().isEmpty()) {
            return WeChatLoginResponse.needBindPhone(
                    Long.valueOf(user.getId()),
                    port
            );
        } else {
            // 已有手机号，直接登录成功
            StpUtil.login(user.getId());
            SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

            WeChatLoginResponse response = new WeChatLoginResponse();
            response.setToken(tokenInfo.getTokenValue());
            response.setMessage("微信登录成功");
            response.setNeedBindPhone(false);
            SessionUtil.setUserRole(userType);

            log.info("微信用户注册并登录成功：userId={}, openId={}, phone={}",
                    user.getId(), user.getWechatOpenId(), user.getPhone());

            return response;
        }
    }

    @Override
    public DashboardStatisticsVO getDashboardStatistics(AdminUserVO currentUser) {
        if (currentUser == null) {
            throw new BusinessException("请先获取用户当前登录信息");
        }

        // 判断是否为区域管理员
        boolean isAreaAdmin = UserType.AREA_ADMIN.equals(currentUser.getRole());
        String areaCode = isAreaAdmin ? currentUser.getManageAreaCode() : null;

        // 先从缓存中获取（区域管理员使用带区域代码的 key）
        String cacheKey = isAreaAdmin ? "area_" + areaCode : "global";
        DashboardStatisticsVO statistics = redisService.get(DashboardStatisticsPrefix.STATISTICS, cacheKey, DashboardStatisticsVO.class);
        if (statistics != null) {
            log.info("从缓存中获取仪表盘统计数据：{}", cacheKey);
            return statistics;
        }

        log.info("从数据库中查询仪表盘统计数据：{}", isAreaAdmin ? "区域管理员 - " + areaCode : "超级管理员");
        statistics = new DashboardStatisticsVO();

        // 1. 统计总用户数 (从 user 表统计)
        Long totalUsers = countUsersByArea(null, areaCode);
        statistics.setTotalUsers(totalUsers);

        // 2. 统计用户按身份分类
        DashboardStatisticsVO.UserIdentityStatistics userIdentityStats = countUserIdentity(areaCode);
        statistics.setUserIdentityStats(userIdentityStats);

        // 3. 统计总机构数
        Long totalInstitutions = countInstitutionsByArea(areaCode);
        statistics.setTotalInstitutions(totalInstitutions);

        // 4. 统计机构按类型分类
        DashboardStatisticsVO.InstitutionTypeStatistics institutionTypeStats = countInstitutionTypes(areaCode);
        statistics.setInstitutionTypeStats(institutionTypeStats);

        // 5. 统计服务学生数
        Long totalStudents = countStudentsByArea(areaCode);
        statistics.setTotalStudents(totalStudents);

        // 6. 统计学生按省份分类
        List<DashboardStatisticsVO.StudentProvinceStatistics> studentProvinceStats = countStudentProvinces(areaCode);
        statistics.setStudentProvinceStats(studentProvinceStats);

        // 7. 统计总预约人次
        Long totalAppointments = countAppointmentsByArea(areaCode, null);
        statistics.setTotalAppointments(totalAppointments);

        // 8. 统计预约按状态分类
        DashboardStatisticsVO.AppointmentStatusStatistics appointmentStatusStats = countAppointmentStatuses(areaCode);
        statistics.setAppointmentStatusStats(appointmentStatusStats);

        // 9. 统计新闻发布数
        Long totalNewsArticles = countNewsByArea(areaCode, null);
        statistics.setTotalNewsArticles(totalNewsArticles);

        // 10. 统计新闻按状态分类及点击量
        DashboardStatisticsVO.NewsStatusStatistics newsStatusStats = countNewsStatusAndViews(areaCode);
        statistics.setNewsStatusStats(newsStatusStats);

        // 11. 统计全域近视率趋势图（近 6 个月）
        List<DashboardStatisticsVO.MyopiaRateTrendPoint> myopiaRateTrend = calculateMyopiaRateTrend(areaCode);
        statistics.setMyopiaRateTrend(myopiaRateTrend);

        // 12. 统计医院机构贡献人次（前十）
        List<DashboardStatisticsVO.InstitutionContribution> institutionContributions = calculateInstitutionContributions(areaCode);
        statistics.setInstitutionContributions(institutionContributions);

        // 设置到缓存中（区域管理员使用带区域代码的 key）
        redisService.set(DashboardStatisticsPrefix.STATISTICS, cacheKey, statistics);

        log.info("获取仪表盘统计数据成功：总用户数={}, 总机构数={}, 服务学生数={}, 总预约人次={}, 新闻发布数={}",
                totalUsers, totalInstitutions, totalStudents, totalAppointments, totalNewsArticles);

        return statistics;
    }

    /**
     * 统计用户总数（支持区域过滤）
     * @param areaCode 区域代码（null 表示不过滤）
     * @return 用户总数
     */
    private Long countUsersByArea(String role, String areaCode) {
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<>();
        if (role != null) {
            query.eq(User::getRole, role);
        }
        if (areaCode != null && !areaCode.isEmpty()) {
            query.eq(User::getAreaCode, areaCode);
        }
        return this.count(query);
    }

    /**
     * 统计用户按身份分类
     * @param areaCode 区域代码
     * @return 用户身份统计
     */
    private DashboardStatisticsVO.UserIdentityStatistics countUserIdentity(String areaCode) {
        DashboardStatisticsVO.UserIdentityStatistics stats = new DashboardStatisticsVO.UserIdentityStatistics();
        stats.setParentCount(countUsersByArea(UserType.PARENT, areaCode));
        stats.setDoctorCount(countUsersByArea(UserType.DOCTOR, areaCode));
        stats.setAdminCount(countUsersByArea(UserType.ADMIN, areaCode));
        stats.setAreaAdminCount(countUsersByArea(UserType.AREA_ADMIN, areaCode));
        return stats;
    }

    /**
     * 统计机构总数（支持区域过滤）
     * @param areaCode 区域代码
     * @return 机构总数
     */
    private Long countInstitutionsByArea(String areaCode) {
        LambdaQueryWrapper<Institution> query = new LambdaQueryWrapper<>();
        if (areaCode != null && !areaCode.isEmpty()) {
            // 根据省份筛选机构
            query.eq(Institution::getProvince, getProvinceName(areaCode));
        }
        return institutionService.count(query);
    }

    /**
     * 统计机构按类型分类
     * @param areaCode 区域代码
     * @return 机构类型统计
     */
    private DashboardStatisticsVO.InstitutionTypeStatistics countInstitutionTypes(String areaCode) {
        DashboardStatisticsVO.InstitutionTypeStatistics stats = new DashboardStatisticsVO.InstitutionTypeStatistics();

        LambdaQueryWrapper<Institution> hospitalQuery = new LambdaQueryWrapper<>();
        hospitalQuery.eq(Institution::getType, "医院");
        if (areaCode != null && !areaCode.isEmpty()) {
            hospitalQuery.eq(Institution::getProvince, getProvinceName(areaCode));
        }
        stats.setHospitalCount(institutionService.count(hospitalQuery));

        LambdaQueryWrapper<Institution> schoolQuery = new LambdaQueryWrapper<>();
        schoolQuery.eq(Institution::getType, "学校");
        if (areaCode != null && !areaCode.isEmpty()) {
            schoolQuery.eq(Institution::getProvince, getProvinceName(areaCode));
        }
        stats.setSchoolCount(institutionService.count(schoolQuery));

        LambdaQueryWrapper<Institution> otherQuery = new LambdaQueryWrapper<>();
        otherQuery.ne(Institution::getType, "医院").ne(Institution::getType, "学校");
        if (areaCode != null && !areaCode.isEmpty()) {
            otherQuery.eq(Institution::getProvince, getProvinceName(areaCode));
        }
        stats.setOtherCount(institutionService.count(otherQuery));

        return stats;
    }

    /**
     * 统计学生总数（支持区域过滤）
     * @param areaCode 区域代码
     * @return 学生总数
     */
    private Long countStudentsByArea(String areaCode) {
        LambdaQueryWrapper<Student> query = new LambdaQueryWrapper<>();
        if (areaCode != null && !areaCode.isEmpty()) {
            query.eq(Student::getProvince, getProvinceName(areaCode));
        }
        return studentService.count(query);
    }

    /**
     * 统计学生按省份分类
     * @param areaCode 区域代码
     * @return 学生省份统计列表
     */
    private List<DashboardStatisticsVO.StudentProvinceStatistics> countStudentProvinces(String areaCode) {
        LambdaQueryWrapper<Student> query = new LambdaQueryWrapper<>();
        if (areaCode != null && !areaCode.isEmpty()) {
            query.eq(Student::getProvince, getProvinceName(areaCode));
        }

        // 按省份分组统计
        query.select(Student::getProvince);
        query.groupBy(Student::getProvince);

        List<Student> students = studentService.list(query);

        // 先过滤掉 null 元素，再过滤掉省份为 null 或空的记录，最后进行分组
        Map<String, Long> provinceCountMap = students.stream()
                .filter(s -> s != null)  // 先过滤 null 对象
                .filter(s -> s.getProvince() != null && !s.getProvince().trim().isEmpty())  // 再过滤空省份
                .collect(Collectors.groupingBy(
                        Student::getProvince,
                        Collectors.counting()
                ));

        List<DashboardStatisticsVO.StudentProvinceStatistics> result = new ArrayList<>();
        for (Map.Entry<String, Long> entry : provinceCountMap.entrySet()) {
            if (entry.getKey() != null && !entry.getKey().isEmpty()) {
                result.add(new DashboardStatisticsVO.StudentProvinceStatistics(entry.getKey(), entry.getValue()));
            }
        }

        // 按数量降序排序
        result.sort((a, b) -> b.getCount().compareTo(a.getCount()));
        return result;
    }

    /**
     * 统计预约总数（支持区域和状态过滤）
     * @param areaCode 区域代码
     * @param status 预约状态
     * @return 预约总数
     */
    private Long countAppointmentsByArea(String areaCode, Integer status) {
        LambdaQueryWrapper<AppointmentSchedule> query = new LambdaQueryWrapper<>();
        if (status != null) {
            query.eq(AppointmentSchedule::getStatus, status);
        }
        if (areaCode != null && !areaCode.isEmpty()) {
            // 通过机构关联区域
            List<String> institutionIds = getInstitutionIdsByProvince(getProvinceName(areaCode));
            if (!institutionIds.isEmpty()) {
                query.in(AppointmentSchedule::getInstitutionId, institutionIds);
            } else {
                // 如果没有机构，返回 0
                return 0L;
            }
        }
        return appointmentScheduleMapper.selectCount(query);
    }

    /**
     * 统计预约按状态分类
     * @param areaCode 区域代码
     * @return 预约状态统计
     */
    private DashboardStatisticsVO.AppointmentStatusStatistics countAppointmentStatuses(String areaCode) {
        DashboardStatisticsVO.AppointmentStatusStatistics stats = new DashboardStatisticsVO.AppointmentStatusStatistics();
        stats.setPendingCount(countAppointmentsByArea(areaCode, 0)); // 待就诊
        stats.setInProgressCount(countAppointmentsByArea(areaCode, 1)); // 就诊中
        stats.setCompletedCount(countAppointmentsByArea(areaCode, 2)); // 已就诊
        stats.setCancelledCount(countAppointmentsByArea(areaCode, -1)); // 已取消
        return stats;
    }

    /**
     * 统计新闻总数（支持区域和状态过滤）
     * @param areaCode 区域代码
     * @param status 新闻状态
     * @return 新闻总数
     */
    private Long countNewsByArea(String areaCode, Integer status) {
        LambdaQueryWrapper<NewsArticle> query = new LambdaQueryWrapper<>();
        if (status != null) {
            query.eq(NewsArticle::getStatus, status);
        } else {
            // 默认只统计已发布的
            query.eq(NewsArticle::getStatus, 1);
            query.le(NewsArticle::getPublishTime, LocalDateTime.now());
        }
        if (areaCode != null && !areaCode.isEmpty()) {
            // 通过创建者关联区域
            List<String> adminIds = getAdminIdsByArea(areaCode);
            if (!adminIds.isEmpty()) {
                query.in(NewsArticle::getCreatorId, adminIds);
            } else {
                // 如果没有管理员，返回 0
                return 0L;
            }
        }
        return newsArticleMapper.selectCount(query);
    }

    /**
     * 统计新闻按状态分类及点击量
     * @param areaCode 区域代码
     * @return 新闻状态统计
     */
    private DashboardStatisticsVO.NewsStatusStatistics countNewsStatusAndViews(String areaCode) {
        DashboardStatisticsVO.NewsStatusStatistics stats = new DashboardStatisticsVO.NewsStatusStatistics();

        // 统计各状态数量
        stats.setDraftCount(countNewsByArea(areaCode, 0)); // 草稿
        stats.setPublishedCount(countNewsByArea(areaCode, 1)); // 已发布
        stats.setOfflineCount(countNewsByArea(areaCode, 2)); // 已下架

        // 统计总点击量
        LambdaQueryWrapper<NewsArticle> viewQuery = new LambdaQueryWrapper<>();
        viewQuery.select(NewsArticle::getViewCount);
        if (areaCode != null && !areaCode.isEmpty()) {
            List<String> adminIds = getAdminIdsByArea(areaCode);
            if (!adminIds.isEmpty()) {
                viewQuery.in(NewsArticle::getCreatorId, adminIds);
            }
        }
        List<NewsArticle> articles = newsArticleMapper.selectList(viewQuery);
        long totalViews = articles.stream()
                .filter(article -> article != null)  // 先过滤 null 对象
                .filter(article -> article.getViewCount() != null)
                .mapToLong(NewsArticle::getViewCount)
                .sum();
        stats.setTotalViewCount(totalViews);

        return stats;
    }

    /**
     * 根据区域代码获取省份名称
     */
    private String getProvinceName(String areaCode) {
        if (areaCode == null || areaCode.isEmpty()) {
            return null;
        }
        RegionUtil.RegionInfo region = RegionUtil.getByCode(areaCode);
        if (region == null) {
            return null;
        }
        // 如果是省级代码，直接返回名称
        if (areaCode.endsWith("0000")) {
            return region.getName();
        }
        // 如果是市级代码，返回所属省份
        String provinceCode = areaCode.substring(0, 2) + "0000";
        RegionUtil.RegionInfo province = RegionUtil.getByCode(provinceCode);
        return province != null ? province.getName() : null;
    }

    /**
     * 根据省份名称获取机构 ID 列表
     */
    private List<String> getInstitutionIdsByProvince(String provinceName) {
        if (provinceName == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<Institution> query = new LambdaQueryWrapper<>();
        query.eq(Institution::getProvince, provinceName);
        query.select(Institution::getId);
        List<Institution> institutions = institutionService.list(query);
        return institutions.stream()
                .map(Institution::getId)
                .collect(Collectors.toList());
    }

    /**
     * 根据区域代码获取管理员 ID 列表
     */
    private List<String> getAdminIdsByArea(String areaCode) {
        if (areaCode == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<>();
        query.eq(User::getAreaCode, areaCode);
        query.and(wrapper -> wrapper
                .eq(User::getRole, UserType.ADMIN)
                .or()
                .eq(User::getRole, UserType.AREA_ADMIN)
        );
        query.select(User::getId);
        List<User> admins = this.list(query);
        return admins.stream()
                .map(User::getId)
                .collect(Collectors.toList());
    }

    /**
     * 计算全域近视率趋势（近 6 个月）
     *
     * @param areaCode 区域代码（null 表示全域）
     * @return 近视率趋势点列表
     */
    private List<DashboardStatisticsVO.MyopiaRateTrendPoint> calculateMyopiaRateTrend(String areaCode) {
        List<DashboardStatisticsVO.MyopiaRateTrendPoint> trendPoints = new ArrayList<>();
        LocalDate now = LocalDate.now();

        // 计算近 6 个月的近视率
        for (int i = 5; i >= 0; i--) {
            LocalDate startDate = now.minusMonths(i).withDayOfMonth(1);
            LocalDate endDate = now.minusMonths(i).withDayOfMonth(now.minusMonths(i).lengthOfMonth());

            // 查询该月的患者总数
            LambdaQueryWrapper<Patient> patientQuery = new LambdaQueryWrapper<>();
            patientQuery.between(Patient::getCreatedAt, startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));
            if (areaCode != null && !areaCode.isEmpty()) {
                // 通过关联学生表获取区域过滤
                List<String> patientIds = getPatientIdsByArea(areaCode);
                if (!patientIds.isEmpty()) {
                    patientQuery.in(Patient::getId, patientIds);
                } else {
                    // 如果没有患者，跳过这个月
                    continue;
                }
            }
            Long totalPatients = patientService.count(patientQuery);

            // 查询该月近视患者数（裸眼视力 < 5.0 视为近视）
            LambdaQueryWrapper<Patient> myopiaQuery = new LambdaQueryWrapper<>();
            myopiaQuery.between(Patient::getCreatedAt, startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));
            if (areaCode != null && !areaCode.isEmpty()) {
                // 通过关联学生表获取区域过滤
                List<String> patientIds = getPatientIdsByArea(areaCode);
                if (!patientIds.isEmpty()) {
                    myopiaQuery.in(Patient::getId, patientIds);
                } else {
                    // 如果没有患者，跳过这个月
                    continue;
                }
            }
            myopiaQuery.and(wrapper -> wrapper
                    .lt(Patient::getLeftBareVision, new BigDecimal("5.0"))
                    .or()
                    .lt(Patient::getRightBareVision, new BigDecimal("5.0"))
            );
            Long myopiaPatients = patientService.count(myopiaQuery);

            // 计算近视率
            Double rate = totalPatients > 0 ? (myopiaPatients * 100.0 / totalPatients) : 0.0;

            DashboardStatisticsVO.MyopiaRateTrendPoint point = new DashboardStatisticsVO.MyopiaRateTrendPoint();
            point.setDate(startDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM")));
            point.setRate(Math.round(rate * 100.0) / 100.0); // 保留两位小数
            trendPoints.add(point);
        }

        return trendPoints;
    }

    /**
     * 计算医院机构贡献人次（前十）
     *
     * @param areaCode 区域代码（null 表示全域）
     * @return 机构贡献列表
     */
    private List<DashboardStatisticsVO.InstitutionContribution> calculateInstitutionContributions(String areaCode) {
        // 先查询所有已结束的预约记录，按机构 ID 分组
        LambdaQueryWrapper<AppointmentSchedule> query = new LambdaQueryWrapper<>();
        query.eq(AppointmentSchedule::getStatus, 2); // 2-已就诊
        if (areaCode != null && !areaCode.isEmpty()) {
            // 通过机构关联区域
            List<String> institutionIds = getInstitutionIdsByProvince(getProvinceName(areaCode));
            if (!institutionIds.isEmpty()) {
                query.in(AppointmentSchedule::getInstitutionId, institutionIds);
            } else {
                // 如果没有机构，直接返回空列表
                return new ArrayList<>();
            }
        }

        List<AppointmentSchedule> appointments = appointmentScheduleMapper.selectList(query);

        // 使用 Map 统计各机构的预约数量
        Map<String, Long> institutionCountMap = appointments.stream()
                .collect(Collectors.groupingBy(
                        AppointmentSchedule::getInstitutionId,
                        Collectors.counting()
                ));

        List<DashboardStatisticsVO.InstitutionContribution> contributions = new ArrayList<>();

        // 遍历统计结果，获取机构名称
        for (Map.Entry<String, Long> entry : institutionCountMap.entrySet()) {
            String institutionId = entry.getKey();
            Long count = entry.getValue();

            // 获取机构名称
            Institution institution = institutionService.getById(institutionId);
            if (institution != null) {
                DashboardStatisticsVO.InstitutionContribution contribution = new DashboardStatisticsVO.InstitutionContribution();
                contribution.setInstitutionName(institution.getName());
                contribution.setContributionCount(count);
                contributions.add(contribution);
            }
        }

        // 按贡献人次降序排序并取前 10
        contributions.sort((c1, c2) -> c2.getContributionCount().compareTo(c1.getContributionCount()));

        return contributions.stream()
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * 根据区域代码获取患者 ID 列表（通过关联学生表）
     */
    private List<String> getPatientIdsByArea(String areaCode) {
        if (areaCode == null) {
            return new ArrayList<>();
        }

        // 先查询该区域的学生 ID 列表
        LambdaQueryWrapper<Student> studentQuery = new LambdaQueryWrapper<>();
        studentQuery.eq(Student::getProvince, getProvinceName(areaCode));
        studentQuery.select(Student::getId);
        List<Student> students = studentService.list(studentQuery);

        if (students.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> studentIds = students.stream()
                .map(Student::getId)
                .collect(Collectors.toList());

        // 再根据学生 ID 查询患者 ID 列表
        LambdaQueryWrapper<Patient> patientQuery = new LambdaQueryWrapper<>();
        patientQuery.in(Patient::getStudentId, studentIds);
        patientQuery.select(Patient::getId);
        List<Patient> patients = patientService.list(patientQuery);

        return patients.stream()
                .map(Patient::getId)
                .collect(Collectors.toList());
    }

    @Override
    public FileInfo uploadAvatar(MultipartFile file) {
        // 获取当前用户
        String phone = StpUtil.getLoginIdAsString();
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 上传文件
        FileInfo fileInfo = fileStorageService.of(file)
                .setPlatform(platform)
                .setPath("avatar/")
                .upload();

        // 更新用户头像 URL
        if (UserType.PARENT.equals(user.getUserDetailType())) {
            Parent parent = parentService.getById(user.getUserDetailId());
            if (parent != null) {
                parent.setAvatarUrl(fileInfo.getUrl());
                parentService.updateById(parent);
            }
        }

        //删除缓存
        SessionUtil.clearUserInfo();
        log.info("用户头像上传成功：userId={}, url={}", user.getId(), fileInfo.getUrl());
        return fileInfo;
    }

    @Override
    public Boolean isNewUser() {
        String phone = StpUtil.getLoginIdAsString();
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 判断是否为新用户（1-是，0-否）
        return user.getNewUser() != null && user.getNewUser() == 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String setNotNewUser() {
        String phone = StpUtil.getLoginIdAsString();
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 设置用户为非新用户
        user.setNewUser(0);
        boolean updated = this.updateById(user);

        if (updated) {
            // 清理用户相关缓存
            redisService.deleteByPattern(UserPagePrefix.USER_PAGE);
            SessionUtil.clearUserInfo();
            log.info("用户已设置为非新用户：userId={}, phone={}", user.getId(), phone);
            return "操作成功";
        } else {
            throw new BusinessException("操作失败");
        }
    }

    /**
     * 异步更新用户登录信息
     * 包括：最后登录时间、登录次数
     * 使用通用异步更新线程池，避免与通知任务相互影响
     *
     * @param userId 用户ID
     */
    @Async("asyncUpdateExecutor")
    public void asyncUpdateLoginInfo(String userId) {
        try {
            User user = this.getById(userId);
            if (user != null) {
                user.setLastLoginTime(LocalDateTime.now());
                if (user.getLoginCount() == null) {
                    user.setLoginCount(1);
                } else {
                    user.setLoginCount(user.getLoginCount() + 1);
                }
                this.updateById(user);
                log.debug("异步更新登录信息成功：userId={}, loginCount={}", userId, user.getLoginCount());
            }
        } catch (Exception e) {
            log.error("异步更新登录信息失败：userId={}", userId, e);
            // 异步异常不影响主流程，只记录日志
        }
    }
}
