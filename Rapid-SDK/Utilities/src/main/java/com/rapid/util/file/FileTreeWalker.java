package com.rapid.util.file;

import java.io.File;

/**
 * 文件树搜寻器
 * @author Scave
 */
public final class FileTreeWalker {

    /**
     * 遍历文件树
     * @param rootDir 文件夹
     * @param visitor FileTreeVisitor实例
     */
    public static void walk(File rootDir, FileTreeVisitor visitor) {
        if (rootDir.isDirectory()) {
            File[] children = rootDir.listFiles();
            if (children != null) {
                for (File child : children) {
                    int result;
                    if (child.isDirectory()) {
                        result = visitor.preVisitDirectory(child);
                        if (result == FileVisitResult.CONTINUE) {
                            walk(child, visitor);
                        } else if (result == FileVisitResult.TERMINATE) {
                            return;
                        }
                    } else {
                        result = visitor.visitFile(child);
                        if (result == FileVisitResult.TERMINATE) {
                            return;
                        }
                    }
                }
            }
        }
    }

    /**
     * 文件树Visitor
     */
    public interface FileTreeVisitor {
        /**
         * 即将扫描文件夹
         * @param dir 文件夹
         * @return 返回访问结果
         */
        int preVisitDirectory(File dir);

        /**
         * 访问到文件
         * @param file 文件
         * @return 返回访问结果
         */
        int visitFile(File file);
    }

    /**
     * 文件访问结果标识类
     */
    public static class FileVisitResult {
        /**
         * 继续扫描
         */
        public final static int CONTINUE = 0;
        /**
         * 跳过扫描当前文件夹
         */
        public final static int SKIP_DIR = 1;
        /**
         * 终止扫描
         */
        public final static int TERMINATE = 2;
    }
}
