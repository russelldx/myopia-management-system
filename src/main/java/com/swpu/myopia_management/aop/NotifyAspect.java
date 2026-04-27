package com.swpu.myopia_management.aop;

import com.swpu.myopia_management.annotation.NotifyMessage;
import com.swpu.myopia_management.constant.MessageEnum;
import com.swpu.myopia_management.service.MessageService;
import com.swpu.myopia_management.service.VisionWarningService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * NotifyAspect
 * 通知异步发送切面
 *
 * @author russell
 * @date 2026/2/27
 */
@Component
@Aspect
@Slf4j
public class NotifyAspect {
    @Resource
    private MessageService messageService;

    @Resource
    private VisionWarningService visionWarningService;

    /**
     * 方法完成后 异步发送通知
     */
    @AfterReturning(
            pointcut = "@annotation(com.swpu.myopia_management.annotation.NotifyMessage)",
            returning = "result"
    )
    public void sendNotify(JoinPoint joinPoint, Object result) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        // 获取注解对象
        NotifyMessage notifyAnnotation = method.getAnnotation(NotifyMessage.class);
        // 提取注解中的属性值
        MessageEnum messageEnum = notifyAnnotation.value();

        String phone = null, patientId = null;

        // 从参数对象成员中获取用户的手机号 或者 患者id
        Object[] args = joinPoint.getArgs();
        // 获取参数名称（需要编译时保留参数名）
        String[] paramNames = signature.getParameterNames();

        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            String paramName = paramNames != null && i < paramNames.length ? paramNames[i] : null;

            if (arg == null) {
                continue;
            }
            if (patientId != null || phone != null) {
                break;
            }

            // 1. 先判断参数名是否匹配
            if ("patientId".equals(paramName) && arg instanceof String) {
                patientId = (String) arg;
                continue;
            }
            if ("phone".equals(paramName) && arg instanceof String) {
                phone = (String) arg;
                continue;
            }

            // 2. 从对象字段中获取
            // 获取phone字段
            if (phone == null) {
                phone = getFieldValue(arg, "phone");
            }
            // 获取患者id字段
            if (patientId == null) {
                patientId = getFieldValue(arg, "patientId");
            }
        }

        if (phone == null && patientId == null) {
            // 从返回结果中查询手机号或患者id
            if (result != null) {
                phone = getFieldValue(result, "phone");
                patientId = getFieldValue(result, "patientId");
            }
        }

        // 发送通知
        if (phone != null || patientId != null) {
            messageService.sendNotification(phone, patientId, messageEnum);
        } else {
            log.warn("没有指定消息的接收者，发送失败");
        }
    }

    /**
     * 方法完成后 异步发送视力预警通知
     */
    @After("@annotation(com.swpu.myopia_management.annotation.NeedVisionWarning)")
    public void visionWarning() {
        visionWarningService.warning();
    }

    // 通用获取字段值
    private String getFieldValue(Object obj, String fieldName) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(obj);
            return value != null ? String.valueOf(value) : null;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }
}