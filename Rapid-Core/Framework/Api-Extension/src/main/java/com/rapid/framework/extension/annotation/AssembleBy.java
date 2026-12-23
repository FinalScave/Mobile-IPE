package com.rapid.framework.extension.annotation;

import com.rapid.framework.extension.assembly.Assembler;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自动装配注解
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface AssembleBy {
    Class<? extends Assembler<?>> value();
}
