package com.rapid.framework.extension.annotation;

import com.rapid.framework.Rapid;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用于指定需要进行依赖注入的字段
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.CONSTRUCTOR})
public @interface Import {
    int unitId() default Rapid.UNIQUE_ID;
    String identifier() default "";
}
