package com.rapid.util.file;

import com.rapid.util.function.Predicate;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.channels.FileChannel;

/**
 * 文件操作工具类
 *
 * @author Scave
 */
@SuppressWarnings("ResultOfMethodCallIgnored")
public class FileUtils {

    /**
     * 根据路径取文件名
     *
     * @param path 文件路径
     */
    public static String getFileName(String path) {
        int i = path.lastIndexOf('/');
        if (i == -1) {
            return path;
        } else {
            return path.substring(i + 1);
        }
    }

    /**
     * 取文件后缀名
     *
     * @param path 文件路径
     */
    public static String getFileExtension(String path) {
        if (path == null) {
            return "";
        }
        int i = path.lastIndexOf('.');
        if (i == -1) {
            return path;
        } else {
            return path.substring(i + 1);
        }
    }

    /**
     * 取文件后缀名
     *
     * @param file 文件
     */
    public static String getFileExtension(File file) {
        if (file == null) {
            return null;
        }
        return getFileExtension(file.getPath());
    }

    /**
     * 取文件前缀名
     *
     * @param file 文件
     */
    public static String getFilePrefix(File file) {
        if (file == null) {
            return null;
        }
        String name = file.getName();
        int i = name.lastIndexOf('.');
        if (i == -1) {
            return name;
        } else {
            return name.substring(0, i);
        }
    }

    /**
     * 取文件前缀名
     *
     * @param path 文件路径
     */
    public static String getFilePrefix(String path) {
        String name = getFileName(path);
        int i = name.lastIndexOf('.');
        if (i == -1) {
            return name;
        } else {
            return name.substring(0, i);
        }
    }

    /**
     * 将文件路径进行相对化
     *
     * @param rootPath 相对的目标文件
     * @param filePath   文件
     */
    public static String relativePath(String rootPath, String filePath) {
        if (filePath.startsWith(rootPath)) {
            return filePath.substring(rootPath.length() + 1);
        }
        return filePath;
    }

    /**
     * 将文件路径进行相对化
     *
     * @param file         文件
     * @param relativeFile 相对的目标文件
     */
    public static String relativePath(File file, File relativeFile) {
        String path1 = file.getPath();
        String path2 = relativeFile.getPath();
        if (path1.startsWith(path2)) {
            return path1.substring(path2.length() + 1);
        }
        return file.getPath();
    }

    /**
     * 将文件路径进行相对化
     *
     * @param file         文件
     * @param relativePath 相对的目标文件
     */
    public static String relativePath(File file, String relativePath) {
        return relativePath(file, new File(relativePath));
    }

    /**
     * 将文件路径进行相对化(不带`/`)
     *
     * @param file         文件
     * @param relativeFile 相对的目标文件
     */
    public static String relativePathNoSep(File file, File relativeFile) {
        if (file.getPath().equals(relativeFile.getPath()))
            return file.getPath();
        return file.getPath().substring(relativeFile.getPath().length() + 1);
    }

    /**
     * 将文件路径进行相对化(不带`/`)
     *
     * @param file         文件
     * @param relativePath 相对的目标文件
     */
    public static String relativePathNoSep(File file, String relativePath) {
        return file.getPath().substring(relativePath.length() + 1);
    }

    /**
     * 复制文件夹
     *
     * @param oldDir  欲复制的文件夹路径
     * @param destDir 欲复制到的文件夹路径
     */
    public static void copyDir(String oldDirPath, String destDirPath) throws IOException {
        copyDir(new File(oldDirPath), new File(destDirPath));
    }

    /**
     * 复制文件夹
     *
     * @param oldDir  欲复制的文件夹
     * @param destDir 欲复制到的文件夹
     */
    public static void copyDir(File oldDir, File destDir) throws IOException {
        File[] children = oldDir.listFiles();
        if (children != null) {
            if (!destDir.exists()) {
                destDir.mkdirs();
            }
            for (File child : children) {
                if (child.isDirectory()) {
                    copyDir(child, new File(destDir, child.getName()));
                }
                if (child.isFile()) {
                    copyFile(child, new File(destDir, child.getName()));
                }
            }
        }
    }

    /**
     * 复制文件夹后删除源文件夹
     *
     * @param oldDirPath  欲复制的文件夹路径
     * @param destDirPath 欲复制到的文件夹路径
     */
    public static void copyDirAndDelete(String oldDirPath, String destDirPath) {
        copyDirAndDelete(new File(oldDirPath), new File(destDirPath));
    }

    /**
     * 复制文件夹后删除源文件夹
     *
     * @param oldDir  欲复制的文件夹
     * @param destDir 欲复制到的文件夹
     */
    public static void copyDirAndDelete(File oldDir, File destDir) {
        if (oldDir.exists()) {
            try {
                copyDir(oldDir, destDir);
            } catch (IOException e) {
                e.printStackTrace();
            }
            delete(oldDir);
        }
    }

    /**
     * 复制单文件
     *
     * @param srcPath 源路径
     * @param dstPath 欲复制到的路径
     * @throws IOException IO异常
     */
    public static void copyFile(String srcPath, String dstPath) throws IOException {
        copyFile(new File(srcPath), new File(dstPath));
    }

    /**
     * 复制单文件
     *
     * @param srcFile 源文件
     * @param dstFile 目标文件
     * @throws IOException IO异常
     */
    public static void copyFile(File srcFile, File dstFile) throws IOException {
        if (!srcFile.exists() || !srcFile.isFile()) {
            return;
        }
        File parentDir = dstFile.getParentFile();
        if (parentDir == null) {
            return;
        }
        if (!parentDir.exists()) {
            parentDir.mkdirs();
        }
        if (!dstFile.exists()) {
            dstFile.createNewFile();
        }
        try (FileInputStream fileIns = new FileInputStream(srcFile); FileOutputStream fileOuts = new FileOutputStream(dstFile); FileChannel source = fileIns.getChannel(); FileChannel destination = fileOuts.getChannel()) {
            destination.transferFrom(source, 0, source.size());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 复制单文件
     *
     * @param fileIn 源文件输入流
     * @param dstFile 目标文件
     * @throws IOException IO异常
     */
    public static void copyFile(InputStream fileIn, File dstFile, boolean autoClose) throws IOException {
        if (fileIn == null) {
            return;
        }
        File parentDir = dstFile.getParentFile();
        if (parentDir == null) {
            return;
        }
        if (!parentDir.exists()) {
            parentDir.mkdirs();
        }
        if (!dstFile.exists()) {
            dstFile.createNewFile();
        }
        try (FileOutputStream fileOuts = new FileOutputStream(dstFile);) {
            StreamUtils.copyStream(fileIn, fileOuts);
            if (autoClose) {
                fileIn.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 读取文件内容
     *
     * @param path 文件路径
     */
    public static String readFile(String path) throws IOException {
        return readFile(new File(path));
    }

    /**
     * 读取文件
     *
     * @param file 文件
     */
    public static String readFile(File file) throws IOException {
        return StreamUtils.readStream(new FileInputStream(file));
    }

    /**
     * 读取文件字节
     *
     * @param file 文件
     */
    public static byte[] readFileBytes(File file) throws IOException {
        FileInputStream fis = new FileInputStream(file);
        byte[] bytes = new byte[fis.available()];
        fis.read(bytes);
        fis.close();
        return bytes;
    }

    /**
     * 写出文件
     *
     * @param content 欲写出内容
     * @param path    欲写到路径
     */
    public static void writeFile(String content, String path) throws IOException {
        writeFile(content, new File(path));
    }

    /**
     * 写出文件
     *
     * @param content 欲写出内容
     * @param file    欲写到文件
     */
    public static void writeFile(String content, File file) throws IOException {
        ensureParentDir(file);
        if (!file.exists()) {
            file.createNewFile();
        }
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file)));
        bw.write(content);
        bw.flush();
        bw.close();
    }

    /**
     * 追加写入文件
     *
     * @param content 欲追加写入内容
     * @param file    文件
     */
    public static void appendWrite(String content, File file) {
        BufferedWriter bw = null;
        try {
            ensureParentDir(file);
            if (!file.exists()) {
                file.createNewFile();
            }
            bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file, true)));
            bw.write(content);
            bw.flush();
            bw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 向文件中写入字节
     *
     * @param bytes 欲写出字节集
     * @param file  文件
     */
    public static void writeFileBytes(byte[] bytes, File file) throws IOException {
        ensureParentDir(file);
        if (!file.exists()) {
            file.createNewFile();
        }
        FileOutputStream fos = new FileOutputStream(file);
        fos.write(bytes);
        fos.flush();
        fos.close();
    }

    /**
     * 删除文件
     *
     * @param path 欲删除文件路径
     */
    public static void delete(String path) {
        File file = new File(path);
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    delete(child);
                }
                file.delete();
            }
        } else {
            file.delete();
        }
    }

    /**
     * 删除文件
     *
     * @param file 欲删除文件
     */
    public static void delete(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    delete(child);
                }
                file.delete();
            }
        } else {
            file.delete();
        }
    }

    /**
     * 删除所有子文件
     *
     * @param file 欲删除文件
     */
    public static void deleteChildren(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    delete(child);
                }
            }
        }
    }

    /**
     * 删除所有子文件
     *
     * @param file 欲删除文件
     */
    public static void deleteChildren(File file, Predicate<File> predicate) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (predicate.test(child)) {
                        delete(child);
                    }
                }
            }
        }
    }

    /**
     * 确认文件路径所在父目录是否存在，若不存在，则创建父目录
     *
     * @param file 文件
     */
    public static void ensureParentDir(File file) {
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
    }
}
