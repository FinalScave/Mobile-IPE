package com.rapid.framework.program;

/**
 * 微程序组件官方验证器
 */
public interface ProgramValidator {
    /**
     * 验证微程序签名是否为官方签名，该接口在不同微程序引擎下具有不同实现，
     * 在使用需要注意根据微程序引擎使用不同的验证器
     * @param path 微程序路径
     * @param listener 回调
     */
    void validate(String path, OnProgramValidateListener listener);

    /**
     * 微程序签名验证监听器
     */
    public interface OnProgramValidateListener {
        /**
         * 通过验证
         */
        void onPass();

        /**
         * 给出风险警告
         */
        void onWarning();
    }
}
