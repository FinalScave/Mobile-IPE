package com.rapid.framework.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用于标注字段为属性
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.FIELD)
public @interface Property {
}
