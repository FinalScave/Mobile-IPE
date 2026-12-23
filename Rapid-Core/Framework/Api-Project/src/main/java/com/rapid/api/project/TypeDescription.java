package com.rapid.api.project;

import android.graphics.drawable.Drawable;

import androidx.annotation.IntDef;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class TypeDescription {
    /**
     * 应用程序
     */
    public final static int APPLICATION = 0;
    /**
     * 控制台程序
     */
    public final static int CONSOLE = 1;
    /**
     * 库程序
     */
    public final static int LIBRARY = 2;

    @Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
    @Retention(RetentionPolicy.CLASS)
    @IntDef(value = {APPLICATION, CONSOLE, LIBRARY}, flag = false)
    public @interface Confirmation {}

    private final String name;
    private final int confirmation;
    private final Drawable icon;

    public TypeDescription(String name, @Confirmation int confirmation, Drawable icon) {
        this.name = name;
        this.confirmation = confirmation;
        this.icon = icon;
    }

    public String getName() {
        return name;
    }

    @Confirmation
    public int getConfirmation() {
        return confirmation;
    }

    public Drawable getIcon() {
        return icon;
    }
}
