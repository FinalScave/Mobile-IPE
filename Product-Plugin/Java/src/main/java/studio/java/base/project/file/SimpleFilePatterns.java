package studio.java.base.project.file;

import androidx.collection.ArraySet;

import studio.java.api.project.file.PatternFilterable;

import java.util.Collections;
import java.util.Set;

public class SimpleFilePatterns implements PatternFilterable {
    private Set<String> includePatterns = new ArraySet<>();
    private Set<String> excludePatterns = new ArraySet<>();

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
