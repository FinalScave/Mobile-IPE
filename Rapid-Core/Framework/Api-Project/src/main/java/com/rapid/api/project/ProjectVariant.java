package com.rapid.api.project;

/**
 * 工程版本
 * @author Scave
 */
public interface ProjectVariant {
    /**
     * 调试版
     */
    ProjectVariant DEBUG = () -> "debug";
    /**
     * 发布版
     */
    ProjectVariant RELEASE = () -> "release";
    /**
     * 未定义
     */
    ProjectVariant UNDEFINED = () -> "undefined";

    default boolean isDebug() {
        return this == DEBUG;
    }

    default boolean isRelease() {
        return this == RELEASE;
    }

    default boolean isUndefined() {
        return this == UNDEFINED;
    }

    /**
     * 获取当前工程管理版本的名称
     */
    String getName();
}
