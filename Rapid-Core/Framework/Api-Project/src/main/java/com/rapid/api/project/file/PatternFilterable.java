package com.rapid.api.project.file;

import java.util.Set;

/**
 * 文件正则匹配接口
 */
public interface PatternFilterable {
    Set<String> getIncludes();

    Set<String> getExcludes();

    PatternFilterable include(String... patterns);

    PatternFilterable exclude(String... patterns);
}
