package studio.java.api.project.file;

import java.util.Set;

/**
 * 文件匹配器
 */
public interface PatternFilterable {
    Set<String> getIncludes();

    Set<String> getExcludes();

    PatternFilterable include(String... patterns);

    PatternFilterable exclude(String... patterns);
}
