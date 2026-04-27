package com.swpu.myopia_management.interceptor;

import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.service.UserService;
import com.swpu.myopia_management.util.SessionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Sa-Token权限接口实现
 * 优化：使用 TokenSession 减少 Redis 查询，提升性能
 */
@Slf4j
@Component
public class StpInterfaceImpl implements StpInterface {
    private final UserService userService;

    public StpInterfaceImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public List<String> getPermissionList(Object loginID, String loginType) {
        return Collections.singletonList("*");
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        try {
            if (!StpUtil.isLogin()) {
                return Collections.emptyList();
            }
            String role = SessionUtil.getUserRole();
            if (role == null || role.trim().isEmpty()) {
                //尝试通过Session获取用户详情，并设置角色
                User userInfo = (User) SessionUtil.getUserInfo();
                if (userInfo != null) {
                    SessionUtil.setUserRole(userInfo.getRole());
                    role = userInfo.getRole();
                } else {
                    User userInfo1 = userService.getUserInfo();
                    if(userInfo1 == null){
                        return Collections.emptyList();
                    }
                    role = userInfo1.getRole();
                }
            }
            return Collections.singletonList(role);
        } catch (Exception e) {
            log.error("获取用户角色失败，loginId: {}", loginId, e);
            // 降级策略：返回空列表，避免阻断业务流程
            return Collections.emptyList();
        }
    }
}
