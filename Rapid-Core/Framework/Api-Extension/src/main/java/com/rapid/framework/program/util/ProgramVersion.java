package com.rapid.framework.program.util;

/**
 * 书契当前微组件环境常量定义
 * @author Scave
 */
public final class ProgramVersion {
    public static final int CURRENT = VersionCode.R2;
    public static final int MIN_COMPATIBLE = VersionCode.R2;
    public final static String CURRENT_NAME = VersionName.R2;

    public static String getUnsupportedMessage(int minSupport) {
        if (minSupport > CURRENT) {
            return "Plugin cannot support current platform version: " + CURRENT;
        }
        if (minSupport < MIN_COMPATIBLE) {
            return "Plugin requires unsupported old platform version: " + minSupport;
        }
        return null;
    }

    public interface VersionCode {
        int R1 = 1;
        int R2 = 2;
    }

    public interface VersionName {
        String R1 = "1.0";
        String R2 = "1.1";
    }
}
