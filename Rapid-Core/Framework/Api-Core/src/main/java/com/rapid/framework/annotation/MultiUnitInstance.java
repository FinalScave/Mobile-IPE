package com.rapid.framework.annotation;

import com.rapid.framework.Rapid;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用于标注指定类对象可在多个框架单元存在（不止一个实例）
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MultiUnitInstance {
    int[] value() default Rapid.UNIQUE_ID;
}
