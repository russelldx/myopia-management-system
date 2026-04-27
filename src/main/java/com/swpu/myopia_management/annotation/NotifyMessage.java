package com.swpu.myopia_management.annotation;

import com.swpu.myopia_management.constant.MessageEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 异步通知注解
 * @author russell
 * @date 2026/2/27
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface NotifyMessage {
    // 通知枚举
    MessageEnum value();
}
