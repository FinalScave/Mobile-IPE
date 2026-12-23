package com.rapid.api.spelling.inspection;

import java.util.Arrays;
import java.util.regex.Pattern;

public class CamelCasePatternSplitter implements Splitter {
    private static final Pattern CAMEL_CASE_PATTERN = Pattern.compile("(?<!(^|[A-Z]))(?=[A-Z])|(?<!^)(?=[A-Z][a-z])");

    @Override
    public Iterable<String> split(String text) {
        return Arrays.asList(text.split(CAMEL_CASE_PATTERN.pattern()));
    }
}
