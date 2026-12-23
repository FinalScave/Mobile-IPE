package com.rapid.framework.data;

/**
 * 系统路径接口
 */
public interface SystemPath {
    /**
     * 私有数据根目录
     */
    String getPrivateRootPath();

    /**
     * 公有数据根目录
     */
    String getPublicRootPath();

    /**
     * 获取配置文件路径
     */
    String getConfigFilePath();

    /**
     * 缓存路径
     */
    String getCachePath();

    /**
     * 下载目录路径
     */
    String getDownloadsPath();

    /**
     * 日志目录路径
     */
    String getLoggingPath();

    /**
     * 备份目录路径
     */
    String getBackupPath();

    /**
     * 获取指定名称目录路径
     * @param name 目录名称
     */
    String getPrivatePath(String name);

    /**
     * 获取指定名称目录路径
     * @param name 目录名称
     */
    String getPublicPath(String name);
}
