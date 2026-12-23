package com.rapid.framework.document.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface PointDescription {
    String bundle();
    String key();
    PointConfigDescription[] configs();
    boolean scoped() default false;
}
