package com.rapid.api.project.structure.extension;

import com.rapid.api.project.structure.PSCheckedNewChildObject;
import com.rapid.api.project.structure.PSObject;
import com.rapid.framework.data.form.Form;

/**
 * 新建文件方式接口
 * @author Scave
 */
public interface PSObjectCreationOption {
    String KEY_FILENAME = "filename";

    /**
     * 获取创建文件方式的名称
     * @return 标题文本
     */
    String getName();

    /**
     * 获取所需创建信息表单
     * 文件名信息对应的Key必须使用 - {@link #KEY_FILENAME}
     */
    default Form getForm() {
        return null;
    }

    /**
     * 创建文件
     * @param parent 所处目录
     * @param form 用户填写的表单
     * @param listener 创建文件监听器
     */
    void create(PSCheckedNewChildObject parent, Form form, OnCreatePSObjectListener listener);

    /**
     * 创建文件监听器
     * @author Scave
     */
    public interface OnCreatePSObjectListener {
        /**
         * 创建成功
         * @param newObject 文件对象
         */
        void onSuccess(PSObject newObject);

        /**
         * 创建失败
         * @param message 错误信息
         */
        void onFail(String message);
    }
}
