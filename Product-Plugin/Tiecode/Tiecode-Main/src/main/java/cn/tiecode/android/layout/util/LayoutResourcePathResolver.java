package cn.tiecode.android.layout.util;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import cn.tiecode.android.project.TiecodeAppProject;

/**
 * 布局设计器资源路径解析工具
 */
public final class LayoutResourcePathResolver {
    private LayoutResourcePathResolver() {
    }

    public static String makeCompilerRelativePath(String currentPath, String selectedPath, File projectDir) {
        if (selectedPath == null || selectedPath.isEmpty()) {
            return selectedPath;
        }
        File selectedFile = canonicalFile(new File(selectedPath));
        File projectFile = canonicalFile(projectDir);
        if (projectFile == null || !isChildOrSelf(projectFile, selectedFile)) {
            return selectedPath;
        }
        File currentDir = getCurrentDir(currentPath, projectFile);
        return relativize(currentDir, selectedFile);
    }

    public static File searchRes(String currentPath, String relativePath, File projectDir) {
        if (relativePath == null || relativePath.isEmpty() || relativePath.startsWith("@")) {
            return null;
        }
        File currentDir = getCurrentDir(currentPath, projectDir);
        File file = new File(currentDir, relativePath);
        if (file.exists()) {
            return canonicalFile(file);
        }
        String compatPath = finalizePathCompatV4(relativePath, new File(currentDir, "__tmp.t").getPath());
        file = new File(compatPath);
        if (file.exists()) {
            return canonicalFile(file);
        }
        File resDir = projectDir == null ? null : new File(projectDir, TiecodeAppProject.TARGET_DIR_RES);
        file = resDir == null ? null : new File(resDir, relativePath);
        if (file != null && file.exists()) {
            return canonicalFile(file);
        }
        return null;
    }

    private static String finalizePathCompatV4(String selectedPath, String currentPath) {
        if (selectedPath.isEmpty()) {
            return selectedPath;
        }
        if (new File(selectedPath).isAbsolute()) {
            return selectedPath;
        }
        if (!selectedPath.startsWith("../")) {
            return selectedPath;
        }
        String result = selectedPath;
        File finalFile = new File(currentPath);
        while (result.startsWith("../")) {
            finalFile = finalFile.getParentFile();
            if (finalFile == null) {
                return selectedPath;
            }
            result = result.substring(3);
        }
        return new File(finalFile, result).getPath();
    }

    private static File getCurrentDir(String currentPath, File fallbackDir) {
        if (currentPath == null || currentPath.isEmpty()) {
            return canonicalFile(fallbackDir);
        }
        File currentFile = new File(currentPath);
        if (currentFile.isDirectory()) {
            return canonicalFile(currentFile);
        }
        File parent = currentFile.getParentFile();
        if (parent != null) {
            return canonicalFile(parent);
        }
        File fallback = canonicalFile(fallbackDir);
        return fallback == null ? canonicalFile(currentFile) : fallback;
    }

    private static String relativize(File currentDir, File targetFile) {
        List<File> currentParents = parents(currentDir);
        List<File> targetParents = parents(targetFile);
        int index = 0;
        int max = Math.min(currentParents.size(), targetParents.size());
        while (index < max && currentParents.get(index).equals(targetParents.get(index))) {
            index++;
        }
        StringBuilder result = new StringBuilder();
        for (int i = index; i < currentParents.size(); i++) {
            appendPathPart(result, "..");
        }
        for (int i = index; i < targetParents.size(); i++) {
            appendPathPart(result, targetParents.get(i).getName());
        }
        return result.length() == 0 ? targetFile.getName() : result.toString();
    }

    private static void appendPathPart(StringBuilder builder, String part) {
        if (builder.length() > 0) {
            builder.append(File.separatorChar);
        }
        builder.append(part);
    }

    private static List<File> parents(File file) {
        List<File> result = new ArrayList<>();
        for (File item = canonicalFile(file); item != null; item = item.getParentFile()) {
            result.add(0, item);
        }
        return result;
    }

    private static boolean isChildOrSelf(File parent, File file) {
        for (File item = file; item != null; item = item.getParentFile()) {
            if (parent.equals(item)) {
                return true;
            }
        }
        return false;
    }

    private static File canonicalFile(File file) {
        if (file == null) {
            return null;
        }
        try {
            return file.getCanonicalFile();
        } catch (IOException e) {
            return file.getAbsoluteFile();
        }
    }
}
