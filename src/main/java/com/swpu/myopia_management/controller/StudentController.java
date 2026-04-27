package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.StudentAdminCreateDTO;
import com.swpu.myopia_management.model.dto.StudentAdminUpdateDTO;
import com.swpu.myopia_management.model.dto.StudentBatchDeleteDTO;
import com.swpu.myopia_management.model.dto.StudentCreateDTO;
import com.swpu.myopia_management.model.dto.StudentQueryDTO;
import com.swpu.myopia_management.model.dto.StudentUpdateDTO;
import com.swpu.myopia_management.model.vo.AdminUserVO;
import com.swpu.myopia_management.model.vo.StudentVO;
import com.swpu.myopia_management.service.StudentService;
import com.swpu.myopia_management.util.SessionUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 学生控制器
 */
@Slf4j
@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
@Tag(name = "学生管理", description = "学生相关信息管理接口")
public class StudentController {

    private final StudentService studentService;

    /**
     * 创建并绑定学生账号
     */
    @PostMapping("/create-and-bind")
    @Operation(summary = "创建并绑定学生账号", description = "家长创建新的学生信息并绑定到自己的账号")
    @SaCheckRole(UserType.PARENT)
    public Result<String> createAndBindStudent(@RequestBody @Valid StudentCreateDTO createDTO) {
        log.info("创建并绑定学生账号请求: {}", createDTO.getName());
        try {
            String result = studentService.createAndBindStudent(createDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("创建并绑定学生账号失败", e);
            return Result.error("创建并绑定学生账号失败: " + e.getMessage());
        }
    }

    /**
     * 获取学生信息
     */
    @GetMapping("/info/{id}")
    @Operation(summary = "获取学生信息", description = "获取当前登录学生的详细信息")
    @SaCheckRole(UserType.PARENT)
    public Result<StudentVO> getStudentInfo(@Parameter(description = "学生ID", required = true)@PathVariable String id) {
        log.info("获取学生信息请求");
        try {
            StudentVO studentInfo = studentService.getStudentInfo(id);
            return Result.success(studentInfo);
        } catch (Exception e) {
            log.error("获取学生信息失败", e);
            return Result.error("获取学生信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有已绑定的学生列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取所有绑定的学生列表", description = "获取所有绑定的学生列表")
    @SaCheckRole(UserType.PARENT)
    public Result<List<StudentVO>> getStudentList() {
        log.info("获取所有已绑定的学生列表请求");
        try {
            List<StudentVO> studentList = studentService.getStudentList();
            if(studentList == null||studentList.isEmpty()){
                return Result.error("未录入学生初筛数据，请于个人中心手动录入或联系学校");
            }
            return Result.success(studentList);
        } catch (Exception e) {
            log.error("获取所有已绑定的学生列表失败", e);
            return Result.error("获取所有已绑定的学生列表失败: " + e.getMessage());
        }
    }

    /**
     * 切换当前学生
     */
    @PostMapping("/switch/{id}")
    @Operation(summary = "切换当前学生", description = "切换当前学生")
    @SaCheckRole(UserType.PARENT)
    public Result<String> switchStudent(@Parameter(description = "学生ID", required = true)@PathVariable String id){
        log.info("切换当前学生请求: {}", id);
        try {
            String result = studentService.switchStudent(id);
            return Result.success(result);
        } catch (Exception e) {
            log.error("切换当前学生失败", e);
            return Result.error("切换当前学生失败: " + e.getMessage());
        }
    }
    /**
     * 获取当前学生信息

     */
    @GetMapping("/current")
    @Operation(summary = "获取当前学生信息", description = "获取当前会话中的学生信息")
    @SaCheckRole(UserType.PARENT)
    public Result<StudentVO> getCurrentStudentInfo() {
        log.info("获取当前学生信息请求");
        try {
            StudentVO studentVO = SessionUtil.getCurrentStudent();
            if (studentVO == null) {
                studentVO = studentService.getCurrentStudentInfo();
            }
            return Result.success(studentVO!=null?studentVO:new StudentVO());
        } catch (Exception e) {
            log.error("获取当前学生信息失败", e);
            return Result.error("获取当前学生信息失败: " + e.getMessage());
        }
    }
    /**
     * 更新当前学生信息
     */
    @PutMapping("/current")
    @Operation(summary = "更新当前学生信息", description = "更新当前会话中的学生信息（只能修改当前学生）")
    @SaCheckRole(UserType.PARENT)
    public Result<String> updateCurrentStudent(@RequestBody @Valid StudentUpdateDTO studentUpdateDTO) {
        try {
            String result = studentService.updateCurrentStudentInfo(studentUpdateDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("更新当前学生信息失败", e);
            return Result.error("更新当前学生信息失败: " + e.getMessage());
        }
    }

    /**
     * 下载学生信息导入模板
     */
    @GetMapping("/import/template")
    @Operation(summary = "下载导入模板", description = "下载学生信息Excel导入模板")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public void downloadImportTemplate(HttpServletResponse response) {
        log.info("下载学生信息导入模板");
        studentService.downloadImportTemplate(response);
    }
    
    /**
     * 分页查询学生信息（管理员端）
     */
    @PostMapping("/page")
    @Operation(summary = "分页查询学生信息", description = "管理员端分页查询所有已导入的学生信息，支持条件查询")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<IPage<StudentVO>> pageStudents(@RequestBody @Valid StudentQueryDTO queryDTO) {
        log.info("分页查询学生信息请求：{}", queryDTO);
        try {
            // 如果是区域管理员，自动设置其管理区域代码
            if (StpUtil.hasRole(UserType.AREA_ADMIN)) {
                AdminUserVO adminUser = (AdminUserVO) SessionUtil.getUserDetail();
                queryDTO.setAreaCode(adminUser.getManageAreaCode());
                log.info("区域管理员查询，自动设置区域代码：{}", adminUser.getManageAreaCode());
            }
            
            IPage<StudentVO> result = studentService.pageStudents(queryDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("分页查询学生信息失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 初筛数据导入
     */
    @PostMapping("/import")
    @Operation(summary = "初始数据导入", description = "导入学生信息Excel 文件")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> importStudents(@RequestParam("file") MultipartFile file) {
        log.info("初始数据导入请求");
        try {
            String result = studentService.importStudents(file);
            return Result.success(result);
        } catch (Exception e) {
            log.error("初始数据导入失败", e);
            return Result.error("导入失败：" + e.getMessage());
        }
    }
    
    /**
     * 管理员手动新增学生信息（包含初筛视力数据）
     */
    @PostMapping("/admin/create")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    @Operation(summary = "管理员手动新增学生", description = "管理员手动录入学生信息及初筛视力数据")
    public Result<String> createStudent(@RequestBody @Valid StudentAdminCreateDTO createDTO) {
        log.info("管理员手动新增学生请求：{}", createDTO.getName());
        try {
            String result = studentService.createStudent(createDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("管理员手动新增学生失败", e);
            return Result.error("新增失败：" + e.getMessage());
        }
    }
    
    /**
     * 管理员修改学生信息（包含初筛视力数据）
     */
    @PutMapping("/admin/update")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    @Operation(summary = "管理员修改学生", description = "管理员修改学生信息及初筛视力数据")
    public Result<String> updateStudent(@RequestBody @Valid StudentAdminUpdateDTO updateDTO) {
        log.info("管理员修改学生请求：ID={}", updateDTO.getId());
        try {
            String result = studentService.updateStudent(updateDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("管理员修改学生失败", e);
            return Result.error("修改失败：" + e.getMessage());
        }
    }
    
    /**
     * 管理员删除学生信息
     */
    @DeleteMapping("/{id}")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    @Operation(summary = "管理员删除学生", description = "管理员删除学生信息及关联的视力数据")
    public Result<String> deleteStudent(@Parameter(description = "学生 ID", required = true) @PathVariable String id) {
        log.info("管理员删除学生请求：ID={}", id);
        try {
            String result = studentService.deleteStudent(id);
            return Result.success(result);
        } catch (Exception e) {
            log.error("管理员删除学生失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    @PostMapping("/batch-delete")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    @Operation(summary = "管理员批量删除学生", description = "管理员批量删除学生信息及关联的视力数据")
    public Result<String> batchDeleteStudents(@RequestBody @Valid StudentBatchDeleteDTO dto) {
        log.info("管理员批量删除学生请求：ids={}", dto.getIds());
        try {
            String result = studentService.batchDeleteStudents(dto.getIds());
            return Result.success(result);
        } catch (Exception e) {
            log.error("管理员批量删除学生失败", e);
            return Result.error("批量删除失败：" + e.getMessage());
        }
    }
    
    
}