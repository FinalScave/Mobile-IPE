package studio.java.base.util.cache;

/**
 * 缓存文件目录命名策略
 * 用于各种缓存文件夹的命名，例如：Qiplat/Cache/.aar 下的aar解压文件夹的命名
 */
public interface CacheNameStrategy {
    String getCacheName();
}
