package cn.tiecode.foundation.tool;

import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import cn.tiecode.foundation.project.TiecodeProject;

/**
 * 源代码迁移器
 * 将旧工程结构迁移到新工程结构
 * @author Scave
 */
public final class SourceMigrator {
    /**
     * 进行迁移工作
     * @param projectDir 工程根目录
     */
    public static void migrate(File projectDir) {
        //如果源代码目录已存在则说明已迁移过
        File srcDir = new File(projectDir, TiecodeProject.SOURCE_DIR_NAME);
        if (srcDir.exists()) {
            return;
        }
        //扫描根目录源文件，如果没有则不进行迁移
        Collection<File> files = scanOldFiles(projectDir);
        if (files.isEmpty()) {
            return;
        }
        //创建源代码目录
        srcDir.mkdir();
        //移动
        for (File file : files) {
            File newFile = new File(srcDir, file.getName());
            try {
                FileUtils.copyFile(file, newFile);
                FileUtils.delete(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static Collection<File> scanOldFiles(File projectDir) {
        List<File> files = new ArrayList<>();
        File[] children = projectDir.listFiles();
        if (children != null) {
            for (File child : children) {
                if (child.getName().endsWith(".t")) {
                    files.add(child);
                }
            }
        }
        return files;
    }
}
