package com.rapid.api.spelling.inspection;

import java.util.regex.Pattern;

public class CamelCasePatternSplitter2 implements Splitter2 {
    private static final Pattern CAMEL_CASE_PATTERN = Pattern.compile("(?<!(^|[A-Z]))(?=[A-Z])|(?<!^)(?=[A-Z][a-z])");

    @Override
    public String[] split(String text) {
        return text.split(CAMEL_CASE_PATTERN.pattern());
    }
}
