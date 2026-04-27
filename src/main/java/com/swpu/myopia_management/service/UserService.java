package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.*;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.vo.*;
import jakarta.validation.Valid;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户表（统一认证）服务接口
 */
public interface UserService extends IService<User> {

    String resetPassword(@Valid ForgotPasswordRequest request);

    LoginResponse login(@Valid LoginRequest loginRequest);

    String sendCode(@Valid String phone, Integer type);

   User getUserInfo();

    BaseUserVO getUserDetail();

    /**
     * 根据 ID 获取用户详情信息
     * @param id 用户 ID
     * @return 用户详情对象（BaseUserVO，支持 parent/doctor/admin）
     */
    BaseUserVO getUserDetailById(String id);


    /**
     * 更新用户详情信息
     * @param updateDTO 用户信息更新 DTO（包含 userType）
     * @return 更新结果
     */
    String updateUserDetail(UserUpdateDTO updateDTO);
    
    /**
     * 分页查询用户
     * @param queryDTO 查询条件
     * @return 用户分页结果
     */
    IPage<UserPageVO> getUserPage(UserPageQueryDTO queryDTO);
    
    /**
     * 添加新用户
     * @param userAddDTO 用户添加DTO
     * @return 添加结果
     */
    String addUser(UserAddDTO userAddDTO);
    
    /**
     * 微信登录
     * @param weChatLoginRequest 微信登录请求DTO
     * @return 微信登录响应
     */
    WeChatLoginResponse wechatLogin(@Valid WeChatLoginRequestDTO weChatLoginRequest);
    
    /**
     * 绑定手机号到微信账号
     * @param request 绑定手机号请求DTO
     * @return 绑定结果
     */
    String bindPhoneToWeChat(BindPhoneRequestDTO request);

 String deleteUser(String id);

 /**
  * 批量删除用户
  * @param ids 用户ID列表
  * @return 删除结果
  */
 String batchDeleteUsers(java.util.List<String> ids);

 String updateUserDetailCurrent(@Valid UserUpdateDTO updateDTO);
    
    /**
     * 获取仪表盘统计数据
     * @return 仪表盘统计数据
     */
    DashboardStatisticsVO getDashboardStatistics(AdminUserVO currentUser);

    /**
     * 上传用户头像
     *
     * @param file   头像文件
     *
     * @return 文件信息
     */
    FileInfo uploadAvatar(MultipartFile file);

    /**
     * 判断当前用户是否为新用户
     * @return true-是新用户，false-不是新用户
     */
    Boolean isNewUser();

    /**
     * 设置当前用户为非新用户
     * @return 操作结果
     */
    String setNotNewUser();
}