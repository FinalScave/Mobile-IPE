package com.rapid.api.component.input;

import androidx.annotation.IntDef;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 一个输入请求
 */
public interface InputRequest {
    int TEXT = 1;
    int OPTION_SINGLE = 2;
    int OPTION_MULTIPLE = 3;

    @InputKind
    int getKind();

    @IntDef({TEXT, OPTION_SINGLE, OPTION_MULTIPLE})
    @Retention(RetentionPolicy.CLASS)
    @Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
    @interface InputKind {
    }
}
