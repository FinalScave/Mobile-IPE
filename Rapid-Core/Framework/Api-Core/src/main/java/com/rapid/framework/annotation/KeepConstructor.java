package com.rapid.framework.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 保持类构造器不混淆
 */
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE})
public @interface KeepConstructor {
}
