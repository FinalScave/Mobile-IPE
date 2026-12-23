package studio.java.base.lang.java.compiler.file;

import androidx.collection.ArraySet;

import studio.java.base.lang.java.util.ClassPathScanner;

import com.rapid.api.lang.engine.baseModel.DocumentContentChange;
import com.rapid.util.file.FileTreeWalker;
import com.rapid.util.file.FileUtils;
import studio.java.base.lang.java.util.StringSearch;
import studio.java.base.project.file.JavaClassVirtualFile;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.framework.vfs.VirtualFile;

/**
 * Java文件各项操作工具类
 * @author Scave
 */
public class JavaFileStore {
    private static final Set<File> sourceRoots = new HashSet<>();
    private static final Map<File, JavaVersionedContent> activeDocuments = new HashMap<>();
    private static final TreeMap<File, JavaFileInfo> javaSources = new TreeMap<>();
    private static Set<String> classNames = new ArraySet<>();


    public static void clearAll(){
        activeDocuments.clear();
        javaSources.clear();
        sourceRoots.clear();
    }

    private static void readInfoFromDisk(File file) {
        try {
            long time = file.lastModified();
            String packageName = StringSearch.packageName(file);
            javaSources.put(file, new JavaFileInfo(time, packageName));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 当设置新的源文件路径集时，使用该方法扫描.java文件C
     * @param root 根路径
     */
    private static void addFiles(File root) {
        FileTreeWalker.walk(root, new FileTreeWalker.FileTreeVisitor() {
            @Override
            public int preVisitDirectory(File dir) {
                return FileTreeWalker.FileVisitResult.CONTINUE;
            }

            @Override
            public int visitFile(File file) {
                if (isJavaFile(file)) {
                    readInfoFromDisk(file);
                }
                return FileTreeWalker.FileVisitResult.CONTINUE;
            }
        });
    }

    public static void setSourceRoots(Set<File> newRoots) {
        for (File root : newRoots) {
            if (!sourceRoots.contains(root)) {
                addFiles(root);
            }
        }
        sourceRoots.clear();
        sourceRoots.addAll(newRoots);
    }

    public static void addClassNamesFromJar(String path) {
        addClassNamesFromJar(new File(path));
    }

    public static void addClassNamesFromJar(File file) {
        Set<String> strings = ClassPathScanner.scanJar(file);
        classNames.addAll(strings);
    }

    public static Set<String> getClassNames() {
        return classNames;
    }

    public static Collection<File> all() {
        return javaSources.keySet();
    }

    /**
     * 根据包名列出所有文件
     * @param packageName 包名
     * @return 文件集合
     */
    public static List<File> list(String packageName) {
        List<File> list = new ArrayList<>();
        for (File file : javaSources.keySet()) {
            if (javaSources.get(file).packageName.equals(packageName)) {
                list.add(file);
            }
        }
        return list;
    }

    /**
     * 判断是否包含指定Java文件
     * @param file 文件对象
     * @return 返回真或假
     */
    public static boolean contains(File file) {
        return isJavaFile(file) && javaSources.containsKey(file);
    }

    /**
     * 返回文件的变更时间
     * @param file 文件对象
     * @return 文件变更的时间戳
     */
    public static long modified(File file) {
        if (activeDocuments.containsKey(file)) {
            return activeDocuments.get(file).modified;
        }
        //如果之前没有检查过，说明是新文件，需要读取其信息
        if (!javaSources.containsKey(file)) {
            readInfoFromDisk(file);
        }
        return javaSources.get(file).modified;
    }

    /**
     * 获取Java文件包名
     * @param file 文件
     * @return 包名
     */
    public static String packageName(File file) {
        //如果缓存中不存在该文件，则先读取其信息
        if (!javaSources.containsKey(file)) {
            readInfoFromDisk(file);
        }
        return javaSources.get(file).packageName;
    }

    /**
     * 获取建议的包名
     * @param file Java源文件
     * @return 包名
     */
    public static String suggestedPackageName(File file) {
        String realRootPath = "";
        for (File sourceRoot : sourceRoots) {
            String rootPath = sourceRoot.getPath();
            if (file.getPath().startsWith(rootPath)) {
                if (rootPath.length() > realRootPath.length()) {
                    realRootPath = rootPath;
                }
            }
        }
        if (!"".equals(realRootPath)) {
            String relativePath = FileUtils.relativePath(file.getParentFile(), realRootPath);
            String packageName = relativePath.replace(File.separatorChar, '.');
            return packageName;
        }
        return "";
    }

    public static void open(LocalVirtualFile session) {
        if (!isJavaFile(session.asURI())) return;
        activeDocuments.put(session.getPhysicalFile(), new JavaVersionedContent(session.asString(), 0));
    }

    public static void rename(VirtualFile oldVirtualFile, VirtualFile newVirtualFile) {
        File oldFile = ((LocalVirtualFile) oldVirtualFile).getPhysicalFile();
        File newFile = ((LocalVirtualFile) newVirtualFile).getPhysicalFile();
        if (!isJavaFile(oldFile)) return;
        JavaVersionedContent versionedContent = activeDocuments.get(oldFile);
        if (versionedContent == null) {
            return;
        }
        activeDocuments.put(newFile, versionedContent);
        activeDocuments.remove(oldFile);
    }

    public static void change(DocumentContentChange params) {
        if (!isJavaFile(params.virtualFile.asURI())) return;
        File file = ((LocalVirtualFile) params.virtualFile).getPhysicalFile();
        activeDocuments.put(file, new JavaVersionedContent(params.newText, 0));
    }

    public static void close(VirtualFile virtualFile) {
        if (!isJavaFile(virtualFile.asURI())) return;
        File file = ((LocalVirtualFile) virtualFile).getPhysicalFile();
        activeDocuments.remove(file);
    }

    public static void remove(URI uri) {
        File file = new File(uri);
        if (file.isDirectory()) {
            FileTreeWalker.walk(file, new FileTreeWalker.FileTreeVisitor() {
                @Override
                public int preVisitDirectory(File dir) {
                    return FileTreeWalker.FileVisitResult.CONTINUE;
                }

                @Override
                public int visitFile(File file) {
                    remove(file);
                    return FileTreeWalker.FileVisitResult.CONTINUE;
                }
            });
        } else {
            remove(file);
        }
    }

    private static void remove(File file) {
        if (!isJavaFile(file)) return;
        activeDocuments.remove(file);
        javaSources.remove(file);
    }

    public static Set<File> activeDocuments() {
        return activeDocuments.keySet();
    }

    /**
     * 获取指定Java文件的文本内容
     * @param file 文件
     * @return 内容
     */
    public static String contents(File file) {
        if (!isJavaFile(file)) {
            throw new RuntimeException(file + " is not a java file");
        }
        if (activeDocuments.containsKey(file)) {
            return activeDocuments.get(file).content;
        }
        try {
            return FileUtils.readFile(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取指定Java文件的输入流
     * @param file 文件对象
     * @return 输入流对象
     */
    public static InputStream inputStream(File file) {
        if (activeDocuments.containsKey(file)) {
            String string = activeDocuments.get(file).content;
            byte[] bytes = string.getBytes();
            return new ByteArrayInputStream(bytes);
        }
        try {
            return new FileInputStream(file);
        } catch (IOException e) {
            byte[] bs = {};
            return new ByteArrayInputStream(bs);
        }
    }

    /**
     * 获取指定Java文件的缓冲阅读器对象
     * @param file 文件
     * @return BufferedReader
     */
    public static BufferedReader bufferedReader(File file) {
        if (activeDocuments.containsKey(file)) {
            String string = activeDocuments.get(file).content;
            return new BufferedReader(new StringReader(string));
        }
        try {
            return new BufferedReader(new FileReader(file));
        } catch (IOException e) {
            return new BufferedReader(new StringReader(""));
        }
    }

    public static BufferedReader lines(File file) {
        return bufferedReader(file);
    }

    /**
     * 根据文本的行列获取其在文本中的索引
     * @param contents 文本
     * @param line 行号
     * @param column 列号
     * @return 索引值
     */
    public static int offset(String contents, int line, int column) {
        line--;
        column--;
        int cursor = 0;
        while (line > 0) {
            if (contents.charAt(cursor) == '\n') {
                line--;
            }
            cursor++;
        }
        return cursor + column;
    }

    /**
     * 判断指定文件是否为Java文件
     * @param file 文件对象
     * @return 返回真或假
     */
    public static boolean isJavaFile(File file) {
        String name = file.getName();
        return name.endsWith(".java") && file.isFile() && !name.equals("module-info.java");
    }

    public static boolean isJavaFile(URI uri) {
        return uri.getScheme().equals("file") && isJavaFile(new File(uri));
    }

    public static boolean isClassFile(VirtualFile virtualFile) {
        return virtualFile instanceof JavaClassVirtualFile;
    }

    static class JavaVersionedContent {
        final String content;
        final int version;
        final long modified = System.currentTimeMillis();

        public JavaVersionedContent(String content, int version) {
            Objects.requireNonNull(content, "content is null");
            this.content = content;
            this.version = version;
        }
    }

    static class JavaFileInfo {
        final long modified;
        final String packageName;

        JavaFileInfo(long modified, String packageName) {
            this.modified = modified;
            this.packageName = packageName;
        }
    }
}