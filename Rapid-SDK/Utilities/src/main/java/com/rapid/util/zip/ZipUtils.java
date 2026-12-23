package com.rapid.util.zip;

import com.rapid.util.file.FileUtils;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ZipUtils {

    /**
     * 字节长度
     */
    private static final int BUFFER_LEN = 8192;

    /**
     * 压缩文件
     *
     * @param srcFiles 欲压缩的文件集合
     * @param zipFile  输出文件
     * @return 返回是否成功
     * @throws IOException IO异常
     */
    public static boolean zipFiles(final Collection<File> srcFiles, final File zipFile) throws IOException {
        return zipFiles(srcFiles, zipFile, null);
    }

    /**
     * 压缩文件
     *
     * @param srcFiles    欲压缩的文件集合
     * @param zipFilePath 输出文件路径
     * @return 返回是否成功
     * @throws IOException IO异常
     */
    public static boolean zipFiles(final Collection<File> srcFiles, final String zipFilePath) throws IOException {
        return zipFiles(srcFiles, zipFilePath, null, null);
    }

    /**
     * 压缩文件
     *
     * @param srcFiles    欲压缩的文件集合
     * @param zipFilePath 输出文件路径
     * @return 返回是否成功
     * @throws IOException IO异常
     */
    public static boolean zipFiles(final Collection<File> srcFiles, final String zipFilePath, ZipFileFilter filter) throws IOException {
        return zipFiles(srcFiles, zipFilePath, null, filter);
    }

    /**
     * 压缩文件
     *
     * @param srcFiles 欲压缩的文件集合
     * @param zipFile  输出文件
     * @param comment  注释
     * @return 返回是否成功
     * @throws IOException IO异常
     */
    public static boolean zipFiles(final Collection<File> srcFiles, final File zipFile, final String comment) throws IOException {
        return zipFiles(srcFiles, zipFile, comment, null);
    }

    /**
     * 压缩文件
     *
     * @param srcFiles 欲压缩的文件集合
     * @param zipFile  输出文件
     * @param comment  注释
     * @return 返回是否成功
     * @throws IOException IO异常
     */
    public static boolean zipFiles(final Collection<File> srcFiles, final File zipFile,
                                   final String comment, ZipFileFilter filter) throws IOException {
        if (srcFiles == null || zipFile == null) return false;
        ZipOutputStream zos = null;
        try {
            zos = new ZipOutputStream(new FileOutputStream(zipFile));
            for (File srcFile : srcFiles) {
                if (!zipFile(srcFile, "", zos, comment, filter)) return false;
            }
            return true;
        } finally {
            if (zos != null) {
                zos.finish();
                zos.close();
            }
        }
    }

    /**
     * 压缩文件
     *
     * @param srcFiles    欲压缩的文件集合
     * @param zipFilePath 输出文件路径
     * @param comment     注释
     * @return 返回是否成功
     * @throws IOException IO异常
     */
    public static boolean zipFiles(final Collection<File> srcFiles, final String zipFilePath, final String comment) throws IOException {
        return zipFiles(srcFiles, zipFilePath, comment, null);
    }

    /**
     * 压缩文件
     *
     * @param srcFiles    欲压缩的文件集合
     * @param zipFilePath 输出文件路径
     * @param comment     注释
     * @return 返回是否成功
     * @throws IOException IO异常
     */
    public static boolean zipFiles(final Collection<File> srcFiles, final String zipFilePath,
                                   final String comment, ZipFileFilter filter) throws IOException {
        if (srcFiles == null || zipFilePath == null) return false;
        ZipOutputStream zos = null;
        try {
            zos = new ZipOutputStream(new FileOutputStream(zipFilePath));
            for (File srcFile : srcFiles) {
                if (!zipFile(srcFile, "", zos, comment, filter)) return false;
            }
            return true;
        } finally {
            if (zos != null) {
                zos.finish();
                zos.close();
            }
        }
    }

    /**
     * 压缩文件
     *
     * @param srcFile     欲压缩文件/文件夹
     * @param zipFilePath 输出文件路径
     * @return 返回是否成功
     * @throws IOException IO异常
     */
    public static boolean zipFile(final File srcFile, final String zipFilePath) throws IOException {
        return zipFile(srcFile, zipFilePath, null);
    }

    /**
     * 压缩文件
     *
     * @param srcFile     欲压缩文件/文件夹
     * @param zipFilePath 输出文件路径
     * @param comment     注释
     * @return 返回是否成功
     * @throws IOException IO异常
     */
    public static boolean zipFile(final File srcFile, final String zipFilePath, final String comment) throws IOException {
        return zipFile(srcFile, zipFilePath, comment, null);
    }

    /**
     * 压缩文件
     *
     * @param srcFile     欲压缩文件/文件夹
     * @param zipFilePath 输出文件路径
     * @param comment     注释
     * @return 返回是否成功
     * @throws IOException IO异常
     */
    public static boolean zipFile(final File srcFile, final String zipFilePath,
                                  final String comment, ZipFileFilter filter) throws IOException {
        if (srcFile == null || zipFilePath == null) return false;
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFilePath))) {
            return zipFile(srcFile, "", zos, comment, filter);
        }
    }

    /**
     * 压缩文件
     *
     * @param srcFile  源文件（夹）
     * @param rootPath 根路径
     * @param zos      压缩包输出流
     * @param comment  注释
     * @return 返回是否成功
     */
    private static boolean zipFile(
            final File srcFile, String rootPath,
            final ZipOutputStream zos, final String comment, ZipFileFilter filter) throws IOException {
        rootPath = rootPath + (isSpace(rootPath) ? "" : File.separator) + srcFile.getName();
        if (filter == null) {
            filter = DEFAULT_FILTER;
        }
        if (srcFile.isDirectory()) {
            if (filter.filter(srcFile)) {
                return true;
            }
            File[] fileList = srcFile.listFiles();
            if (fileList == null || fileList.length <= 0) {
                ZipEntry entry = new ZipEntry(rootPath + File.separator);
                entry.setComment(comment);
                zos.putNextEntry(entry);
                zos.closeEntry();
            } else {
                for (File file : fileList) {
                    if (filter.filter(file)) {
                        continue;
                    }
                    if (!zipFile(file, rootPath, zos, comment, filter)) return false;
                }
            }
        } else {
            if (filter.filter(srcFile)) {
                return true;
            }
            InputStream is = null;
            try {
                is = new BufferedInputStream(new FileInputStream(srcFile));
                ZipEntry entry = new ZipEntry(rootPath);
                entry.setComment(comment);
                zos.putNextEntry(entry);
                byte buffer[] = new byte[BUFFER_LEN];
                int len;
                while ((len = is.read(buffer, 0, BUFFER_LEN)) != -1) {
                    zos.write(buffer, 0, len);
                }
                zos.closeEntry();
            } finally {
                if (is != null) {
                    is.close();
                }
            }
        }
        return true;
    }

    public final static ZipFileFilter DEFAULT_FILTER = new ZipFileFilter() {
        @Override
        public boolean filter(File file) {
            return false;
        }
    };

    public interface ZipFileFilter {
        boolean filter(File file);
    }

    /**
     * 解压指定文件到指定目录
     *
     * @param inFile     欲解压zip文件
     * @param outDirPath 欲解压到文件夹
     * @throws IOException IO异常
     */
    @SuppressWarnings("ResultOfMethodCallIgnored")
    public static void unzipFile(String inFile, String outDirPath) throws IOException {
        ZipInputStream inZip = new ZipInputStream(new FileInputStream(inFile));
        ZipEntry zipEntry;
        String szName = "";
        while ((zipEntry = inZip.getNextEntry()) != null) {
            szName = zipEntry.getName();
            if (zipEntry.isDirectory()) {
                szName = szName.substring(0, szName.length() - 1);
                File folder = new File(outDirPath + File.separator + szName);
                folder.mkdirs();
            } else {
                File file = new File(outDirPath + File.separator + szName);
                FileUtils.ensureParentDir(file);
                if (!file.exists()) {
                    file.createNewFile();
                }
                FileOutputStream out = new FileOutputStream(file);
                int len;
                byte[] buffer = new byte[1024];
                while ((len = inZip.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                    out.flush();
                }
                out.close();
            }
        }
        inZip.close();
    }

    /**
     * 解压指定文件到指定目录
     *
     * @param zipFileIn  欲解压zip文件输入流
     * @param outDirPath 欲解压到文件夹
     * @throws IOException IO异常
     */
    @SuppressWarnings("ResultOfMethodCallIgnored")
    public static void unzipSteam(InputStream zipFileIn, String outDirPath) throws IOException {
        ZipInputStream inZip = new ZipInputStream(zipFileIn);
        ZipEntry zipEntry;
        String szName = "";
        while ((zipEntry = inZip.getNextEntry()) != null) {
            szName = zipEntry.getName();
            if (zipEntry.isDirectory()) {
                szName = szName.substring(0, szName.length() - 1);
                File folder = new File(outDirPath + File.separator + szName);
                folder.mkdirs();
            } else {
                File file = new File(outDirPath + File.separator + szName);
                FileUtils.ensureParentDir(file);
                if (!file.exists()) {
                    file.createNewFile();
                }
                FileOutputStream out = new FileOutputStream(file);
                int len;
                byte[] buffer = new byte[1024];
                while ((len = inZip.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                    out.flush();
                }
                out.close();
            }
        }
        zipFileIn.close();
        inZip.close();
    }

    public static boolean hasEntry(InputStream zipIn, String entryName) throws IOException {
        ZipInputStream inZip = new ZipInputStream(zipIn);
        ZipEntry zipEntry;
        while ((zipEntry = inZip.getNextEntry()) != null) {
            String name = zipEntry.getName();
            if (!zipEntry.isDirectory() && entryName.equals(name)) {
                return true;
            }
        }
        zipIn.close();
        inZip.close();
        return false;
    }

    public static String readEntry(InputStream zipIn, String entryName) throws IOException {
        ZipInputStream inZip = new ZipInputStream(zipIn);
        ZipEntry zipEntry;
        while ((zipEntry = inZip.getNextEntry()) != null) {
            String name = zipEntry.getName();
            if (!zipEntry.isDirectory() && entryName.equals(name)) {
                int len;
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                while ((len = inZip.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                    out.flush();
                }
                String text = out.toString();
                out.close();
                return text;
            }
        }
        zipIn.close();
        inZip.close();
        return null;
    }

    private static boolean isSpace(final String s) {
        if (s == null) return true;
        for (int i = 0, len = s.length(); i < len; ++i) {
            if (!Character.isWhitespace(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

}