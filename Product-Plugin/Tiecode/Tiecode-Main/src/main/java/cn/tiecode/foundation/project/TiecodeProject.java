package cn.tiecode.foundation.project;

import com.rapid.api.project.CodeProject;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import cn.tiecode.compiler.component.TCTargetPlatform;
import cn.tiecode.compiler.foundation.TCSourceVersion;
import cn.tiecode.foundation.project.component.FirstTimeOpening;

public abstract class TiecodeProject extends CodeProject {
    public final static String BUILD_DIR_NAME = "build";
    public final static String SOURCE_DIR_NAME = "源代码";
    public final static String LIB_DIR_NAME = "绳包";

    public TiecodeProject() {
        addComponent(new FirstTimeOpening());
    }

    public Set<File> getSourceRoots() {
        Set<File> result = new HashSet<>();
        File srcDir = getChildFile(SOURCE_DIR_NAME);
        if (srcDir.exists()) {
            result.add(srcDir);
        } else {
            result.add(getProjectDir());
        }
        File libDir = getChildFile(LIB_DIR_NAME);
        if (libDir.exists()) {
            File[] libDirs = libDir.listFiles();
            if (libDirs != null) {
                for (File dir : libDirs) {
                    File libSrcDir = new File(dir, SOURCE_DIR_NAME);
                    if (libSrcDir.exists()) {
                        result.add(libSrcDir);
                    } else {
                        result.add(dir);
                    }
                }
            }
        }
        return result;
    }

    public File getBuildDir() {
        return getChildFile(BUILD_DIR_NAME);
    }

    public File getLibRootDir() {
        return getChildFile(LIB_DIR_NAME);
    }

    public List<File> scanCompileSources() {
        List<File> files = new ArrayList<>();
        // 扫描工程目录
        scanProjectDir(files, getProjectDir());
        // 扫描类库目录
        File projectLibDir = getChildFile(LIB_DIR_NAME);
        File[] libDirs = projectLibDir.listFiles();
        if (libDirs != null) {
            for (File libDir : libDirs) {
                scanProjectDir(files, libDir);
            }
        }
        return files;
    }

    private void scanProjectDir(Collection<File> files, File dir) {
        // "源文件“目录
        File sourceDir = new File(dir, SOURCE_DIR_NAME);
        if (sourceDir.exists()) {
            enterDirFiles(files, sourceDir);
        } else {
            // 兼容以前的工程结构，扫描根目录
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (child.isFile() && child.getName().endsWith(".t")) {
                        files.add(child);
                    }
                }
            }
        }
    }

    private void enterDirFiles(Collection<File> files, File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    enterDirFiles(files, child);
                }
            }
        } else if (file.getName().endsWith(".t")) {
            files.add(file);
        }
    }

    /**
     * 获取绳包安装目录
     */
    public abstract File getLibInstallDir();

    /**
     * 获取包名
     */
    public abstract String getNamespace();

    /**
     * 获取基本库路径
     */
    public abstract File getBaseLibDir();

    /**
     * 获取源码版本
     */
    public TCSourceVersion getSourceVersion() {
        return TCSourceVersion.VERSION_4_7;
    }

    public abstract TCTargetPlatform getPlatform();
}
