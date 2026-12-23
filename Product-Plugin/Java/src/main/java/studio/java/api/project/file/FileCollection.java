package studio.java.api.project.file;

import java.io.File;
import java.util.Set;

/**
 * 文件集合
 */
public interface FileCollection {
    /**
     * 获取所有文件
     */
    Set<File> getFiles();
}
