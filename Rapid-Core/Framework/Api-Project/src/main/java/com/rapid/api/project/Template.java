package com.rapid.api.project;

import android.graphics.drawable.Drawable;

import com.rapid.framework.data.form.Form;

public interface Template<T extends Project> {
    /**
     * 获取模板名称
     *
     * @return 模板名称
     */
    String getName();

    /**
     * 获取模板预览图
     *
     * @return 预览图Drawable对象
     */
    Drawable getPicture();

    /**
     * 获取默认工程名称
     *
     * @return 名称
     */
    String getDefaultProjectName();

    /**
     * 获取所需创建信息表单
     */
    Form getForm();

    /**
     * 根据当前模板创建工程
     *
     * @param project 工程
     * @param form 工程创建信息表
     * @param listener 创建工程监听器
     */
    void create(T project, Form form, Project.OnProjectCreateListener listener);
}
