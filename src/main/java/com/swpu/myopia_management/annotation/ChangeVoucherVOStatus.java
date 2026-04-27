package com.swpu.myopia_management.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 优惠券VO状态修改注解
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ChangeVoucherVOStatus {
    String value() default "";
}
