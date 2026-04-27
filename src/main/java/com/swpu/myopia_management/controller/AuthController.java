package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.dto.*;
import com.swpu.myopia_management.model.vo.BaseUserVO;
import com.swpu.myopia_management.model.vo.DashboardStatisticsVO;
import com.swpu.myopia_management.model.vo.LoginResponse;
import com.swpu.myopia_management.model.vo.WeChatLoginResponse;
import com.swpu.myopia_management.model.vo.UserPageVO;
import com.swpu.myopia_management.model.vo.AdminUserVO;
import com.swpu.myopia_management.service.UserService;
import com.swpu.myopia_management.util.SessionUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 统一认证控制器 - 整合管理员、教师、学院登录
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Tag(name = "统一认证", description = "鉴权接口，支持登录，登出，获取角色,获取用户信息,用户管理")
@Valid
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 统一登录接口（手机号）
     */
    @PostMapping("/login")
    @Operation(summary = "统一登录", description = "统一登录接口，返回Token和用户信息，只适用于手机号登录")
    public Result<LoginResponse> login(@RequestBody @Valid LoginRequest loginRequest) {
        log.info("统一登录请求: {}", loginRequest.getPhone());
        LoginResponse response = userService.login(loginRequest);
        if (response == null){
            return Result.error("用户名错误");
        }
        return Result.success(response);
    }

    /**
     * 微信登录接口
     */
    @PostMapping("/wechat-login")
    @Operation(summary = "微信登录", description = "通过微信授权码进行登录，仅支持家长端")
    public Result<WeChatLoginResponse> wechatLogin(@RequestBody @Valid WeChatLoginRequestDTO request) {
        // 微信登录只适用于家长端
        if (request.getPort() != 1) {
            return Result.error("微信登录仅支持家长端");
        }
        
        log.info("微信登录请求: port={}", request.getPort());
        try {
            WeChatLoginResponse response = userService.wechatLogin(request);
            return Result.success(response);
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("微信登录失败", e);
            return Result.error("微信登录失败: " + e.getMessage());
        }
    }

    /**
     * 微信绑定手机号
     */
    @PostMapping("/bind-phone")
    @Operation(summary = "微信绑定手机号", description = "为微信账号绑定手机号")
    @SaCheckRole(UserType.PARENT)
    public Result<String> bindPhoneToWeChat(@RequestBody @Valid BindPhoneRequestDTO request) {
        log.info("微信绑定手机号请求: userId={}, phone={}", request.getUserId(), request.getPhone());
        try {
            String result = userService.bindPhoneToWeChat(request);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("微信绑定手机号失败", e);
            return Result.error("绑定失败: " + e.getMessage());
        }
    }


    /**
     * 统一登出接口
     */
    @PostMapping("/logout")
    @Operation(summary = "统一登出", description = "用户退出登录")
    public Result<String> logout() {
        // 获取当前用户信息
        String userId = null;
        try {
            if (StpUtil.isLogin()) {
                userId = StpUtil.getLoginIdAsString();
                log.info("用户登出: 用户ID={}", userId);
            }
        } catch (Exception e) {
            log.debug("获取登出用户信息失败", e);
        }
        
        // 先清除 TokenSession 缓存（避免内存泄漏）
        SessionUtil.clearAllUserInfo();
        log.debug("已清除用户 TokenSession 缓存: userId={}", userId);
        
        // Sa-Token登出
        StpUtil.logout();
        
        log.info("用户登出成功: userId={}", userId);
        return Result.success("登出成功");
    }

    /**
     * 发送手机验证码
     */
    @PostMapping("/send-code")
    @Operation(summary = "发送手机验证码", description = "发送手机验证码")
    public Result<String> sendCode(@RequestBody @Valid CodeRequest request) {
        log.info("发送手机验证码请求: {}", request.getPhone());
        String result = userService.sendCode(request.getPhone(),request.getType());
        return Result.success(result);
    }

    /**
     * 获取当前用户角色
     */
    @GetMapping("/getRole")
    @Operation(summary = "获取当前用户角色", description = "获取当前用户角色")
    public Result<List<String>> getRole() {
        log.info("获取当前用户角色");
        List<String> role = StpUtil.getRoleList();
        if(role == null){
            return Result.error("用户无角色");
        }
        return Result.success(role);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/getUserInfo")
    @Operation(summary = "获取当前用户信息", description = "获取当前用户信息（支持 parent/doctor/admin 三端）")
    public Result<Object> getUserInfo() {
        log.info("获取当前用户信息");
        Object userInfo = SessionUtil.getUserInfo();
        if(userInfo == null){
           //尝试获取登录用户信息并存入会话
            userInfo = userService.getUserInfo();
            if(userInfo == null){
                return Result.error("用户信息获取失败");
            }
        }
        return Result.success(userInfo);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/getUserDetail")
    @Operation(summary = "获取当前用户详情", description = "获取用户详情")
    public Result<BaseUserVO> getUserDetail() {
        log.info("获取用户详情");

        BaseUserVO user = (BaseUserVO) SessionUtil.getUserDetail();
        if(user == null){
            user = userService.getUserDetail();
            if(user == null){
                return Result.error("用户详情获取失败");
            }
        }
        return Result.success(user);
    }
    

    
    /**
     * 根据 ID 获取用户详情信息
     */
    @GetMapping("/user-detail/{id}")
    @Operation(summary = "获取用户详情信息(管理端)", description = "根据用户 ID 获取用户详情信息（parent/doctor/admin 具体信息）")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<BaseUserVO> getUserDetailById(@Parameter(description = "用户 ID", required = true) @PathVariable String id) {
        log.info("获取用户详情信息请求：userId={}", id);
        try {
            BaseUserVO userDetail = userService.getUserDetailById(id);
            if (userDetail == null) {
                return Result.error("用户详情不存在");
            }
            return Result.success(userDetail);
        } catch (Exception e) {
            log.error("获取用户详情信息失败", e);
            return Result.error("获取用户详情信息失败：" + e.getMessage());
        }
    }

    /**
     * 重置密码
     */
    @PostMapping("/forgot-password/reset")
    @Operation(summary = "重置密码", description = "通过邮箱和验证码重置密码")
    public Result<String> resetPassword(@RequestBody @Valid ForgotPasswordRequest request) {
        log.info("重置密码请求: {}", request.getPhone());
        try {
            String result = userService.resetPassword(request);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("重置密码失败", e);
            return Result.error("重置密码失败: " + e.getMessage());
        }
    }
    

    
    /**
     * 更新用户信息
     */
    @PutMapping("/user-detail")
    @Operation(summary = "更新用户信息（管理端）", description = "更新用户信息（支持 parent/admin/doctor 三种用户类型）")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> updateUserDetail(@RequestBody @Valid UserUpdateDTO updateDTO) {
        log.info("更新用户详情信息请求：用户类型={}, 用户 ID={}", updateDTO.getUserType(), updateDTO.getId());
        try {
            String result = userService.updateUserDetail(updateDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("更新用户详情信息失败", e);
            return Result.error("更新用户详情信息失败：" + e.getMessage());
        }
    }

    /**
     * 更新当前用户信息
     */
    @PutMapping("/user-detail/current")
    @Operation(summary = "更新当前用户信息", description = "更新当前用户信息")
    public Result<String> updateUserDetailCurrent(@RequestBody @Valid UserUpdateDTO updateDTO) {
        log.info("更新当前用户详情信息请求：用户类型={}", updateDTO.getUserType());
        try {
            String result = userService.updateUserDetailCurrent(updateDTO);
            return Result.success(result);
            } catch (Exception e) {
            log.error("更新当前用户详情信息失败", e);
            return Result.error("更新当前用户详情信息失败：" + e.getMessage());
            }
    }

    /**
     * 分页查询所有用户
     */
    @PostMapping("/users/page")
    @Operation(summary = "分页查询用户", description = "分页查询所有用户，支持按身份类型、姓名等条件查询")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<IPage<UserPageVO>> getUserPage(@Valid @RequestBody UserPageQueryDTO queryDTO) {
        log.info("分页查询用户请求：pageNum={}, pageSize={}, name={}, userType={}", 
                queryDTO.getPageNum(), queryDTO.getPageSize(), queryDTO.getName(), queryDTO.getUserType());
        try {
            // 如果是区域管理员，自动设置其管理区域代码
            if (StpUtil.hasRole(UserType.AREA_ADMIN)) {
                AdminUserVO adminUser = (AdminUserVO) SessionUtil.getUserDetail();
                queryDTO.setAreaCode(adminUser.getManageAreaCode());
                log.info("区域管理员查询，自动设置区域代码：{}", adminUser.getManageAreaCode());
            }
            
            IPage<UserPageVO> result = userService.getUserPage(queryDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("分页查询用户失败", e);
            return Result.error("分页查询用户失败：" + e.getMessage());
        }
    }

    /**
     * 添加新用户
     */
    @PostMapping("/users")
    @Operation(summary = "添加新用户", description = "添加新用户，支持管理员、医院管理员、家长等身份类型")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> addUser(@RequestBody @Valid UserAddDTO userAddDTO) {
        log.info("添加新用户请求: name={}, phone={}, userType={}", 
                userAddDTO.getName(), userAddDTO.getPhone(), userAddDTO.getUserType());
        try {
            String result = userService.addUser(userAddDTO);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("添加新用户失败", e);
            return Result.error("添加新用户失败: " + e.getMessage());
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/user/delete/{id}")
    @Operation(summary = "删除用户", description = "删除用户")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN},mode = SaMode.OR)
    public Result<String> deleteUser(@Parameter(description = "用户 ID", required = true) @PathVariable String id) {
        log.info("删除用户请求：userId={}", id);
        try {
            String result = userService.deleteUser(id);
            return Result.success(result);
        } catch (Exception e) {
            log.error("删除用户失败", e);
            return Result.error("删除用户失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除用户
     */
    @PostMapping("/user/batch-delete")
    @Operation(summary = "批量删除用户", description = "批量删除用户")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> batchDeleteUsers(@RequestBody @Valid UserBatchDeleteDTO dto) {
        log.info("批量删除用户请求：ids={}", dto.getIds());
        try {
            String result = userService.batchDeleteUsers(dto.getIds());
            return Result.success(result);
        } catch (Exception e) {
            log.error("批量删除用户失败", e);
            return Result.error("批量删除用户失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/dashboard/statistics")
    @Operation(summary = "获取仪表盘统计数据", description = "获取总用户数、总机构数、服务学生数、总预约人次、新闻发布数等统计数据")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<DashboardStatisticsVO> getDashboardStatistics() {
        log.info("获取仪表盘统计数据请求");
        try {
            AdminUserVO adminUser = (AdminUserVO) SessionUtil.getUserDetail();
            DashboardStatisticsVO statistics = userService.getDashboardStatistics(adminUser);
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取仪表盘统计数据失败", e);
            return Result.error("获取仪表盘统计数据失败：" + e.getMessage());
        }
    }

    /**
     * 上传用户头像
     */
    @PostMapping("/upload-avatar")
    @Operation(summary = "上传用户头像", description = "上传用户头像文件")
    @SaCheckRole(UserType.PARENT)
    public Result<FileInfo> uploadAvatar(@Parameter(description = "头像文件", required = true) @RequestParam("file") MultipartFile file) {
        try {
            FileInfo fileInfo = userService.uploadAvatar(file);
            return Result.success(fileInfo);
        } catch (Exception e) {
            log.error("上传用户头像失败", e);
            return Result.error("上传用户头像失败：" + e.getMessage());
        }
    }

    /**
     * 判断当前用户是否为新用户
     */
    @GetMapping("/isNewUser")
    @Operation(summary = "判断是否新用户", description = "判断当前登录用户是否为新用户，调用后会自动设置为非新用户")
    public Result<Boolean> isNewUser() {
        log.info("判断是否为新用户");
        Boolean isNewUser = userService.isNewUser();
        // 如果是新用户，调用一次后设置为 false
        if (isNewUser) {
            userService.setNotNewUser();
        }
        return Result.success(isNewUser);
    }
}
