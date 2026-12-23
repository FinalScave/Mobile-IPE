package studio.java.base.lang.java.util;

import java.io.File;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 类扫描器
 */
public final class ClassPathScanner {

    /**
     * 扫描类库文件夹
     *
     * @param dir 类库文件夹
     * @return 类名集合
     */
    public static Set<File> getJarsInDir(File dir) {
        Set<File> paths = new HashSet<>();
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().endsWith(".jar")) {
                    paths.add(file);
                }
            }
        }
        return paths;
    }

    /**
     * 扫描类库文件夹
     *
     * @param libDirs 类库文件夹
     * @return 类名集合
     */
    public static Set<String> scanLib(Set<File> libDirs) {
        Set<String> names = new HashSet<>();
        for (File libDir : libDirs) {
            File[] files = libDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.getName().endsWith(".jar")) {
                        names.addAll(scanJar(file));
                    }
                }
            }
        }
        return names;
    }

    /**
     * 扫描Jar包
     *
     * @param jarFile Jar文件
     * @return 类名集合
     */
    public static Set<String> scanJar(File jarFile) {
        Set<String> classes = new HashSet<>();
        try {
            JarFile file = new JarFile(jarFile);
            Enumeration<JarEntry> entries = file.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                int index = name.lastIndexOf(".class");
                if (index != -1) {
                    name = name.substring(0, index);
                    name = name.replace('/', '.');
                    name = name.replace('$', '.');
                    int index2 = name.lastIndexOf('.');
                    if (Character.isJavaIdentifierPart(name.substring(index2 + 1).charAt(0))) {
                        classes.add(name);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return classes;
    }
}
