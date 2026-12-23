package com.rapid.boot.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Created by Scave on 2024/12/5
 */
@Retention(RetentionPolicy.SOURCE)
@Target(ElementType.METHOD)
public @interface CommandRegistry {
    String group();
    String id();
    String displayName();
    String displayNameEn() default "";
}
