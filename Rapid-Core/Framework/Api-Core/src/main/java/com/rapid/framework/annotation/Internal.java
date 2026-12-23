package com.rapid.framework.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 用于标记仅供内部使用的公开方法成员
 * @author Scave
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface Internal {
}
