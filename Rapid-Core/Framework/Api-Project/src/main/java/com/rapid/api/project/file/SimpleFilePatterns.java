package com.rapid.api.project.file;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class SimpleFilePatterns implements PatternFilterable {
    private Set<String> includePatterns = new HashSet<>();
    private Set<String> excludePatterns = new HashSet<>();

    @Override
    public Set<String> getIncludes() {
        return includePatterns;
    }

    @Override
    public Set<String> getExcludes() {
        return excludePatterns;
    }

    @Override
    public PatternFilterable include(String... patterns) {
        Collections.addAll(includePatterns, patterns);
        return this;
    }

    @Override
    public PatternFilterable exclude(String... patterns) {
        Collections.addAll(excludePatterns, patterns);
        return this;
    }
}
