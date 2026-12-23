package com.rapid.framework.extension;

/**
 * 扩展点激活错误
 */
public class ActivateException extends Exception {
    public ActivateException(String message) {
        super(message);
    }

    public ActivateException(String message, Throwable cause) {
        super(message, cause);
    }
}
