package com.rapid.boot.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用于标注类需要注册到JS环境
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface JSModule {
    String name() default "";
}
