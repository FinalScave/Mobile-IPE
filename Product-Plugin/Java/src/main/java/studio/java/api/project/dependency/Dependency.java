package studio.java.api.project.dependency;

import androidx.annotation.NonNull;

import java.util.Set;

/**
 * 依赖
 */
public interface Dependency {
    DependencyScope getScope();

    /**
     * 获取依赖要参与项目构建的所有文件(jar/aar)
     */
    Set<LibraryFile> getLibraryFiles();

    @NonNull
    @Override
    String toString();
}
