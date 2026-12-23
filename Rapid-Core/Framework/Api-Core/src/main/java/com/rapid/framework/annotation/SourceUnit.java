package com.rapid.framework.annotation;

import com.rapid.framework.Rapid;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用于指定依赖的框架单元是哪个单元，一般用于区分获取不同单元的数据
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface SourceUnit {
    int unitId() default Rapid.UNIQUE_ID;
    String identifier() default "";
}
