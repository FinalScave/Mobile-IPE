package cn.tiecode.android.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class StackTraceParser {
    private static final Pattern STACK_TRACE_LINE_PATTERN =
            Pattern.compile("^\\s*at\\s+(.+)\\(([^():]+):(\\d+)\\)\\s*$");

    public static class StackTraceStart {
        public String exceptionClass;
        public String message;

        public StackTraceStart() {
        }

        public StackTraceStart(String exceptionClass, String message) {
            this.exceptionClass = exceptionClass;
            this.message = message;
        }
    }

    public static class StackTraceLine {
        public String className;
        public String methodName;
        public String filename;
        public int lineNumber;

        public StackTraceLine() {
        }

        public StackTraceLine(String className, String methodName, String filename, int lineNumber) {
            this.className = className;
            this.methodName = methodName;
            this.filename = filename;
            this.lineNumber = lineNumber;
        }
    }

    public static StackTraceStart parseStackTraceStart(String line) {
        if (line == null) {
            return null;
        }
        int index = line.indexOf(':');
        if (index == -1) {
            return null;
        }
        String className = line.substring(0, index);
        String message = line.substring(index + 1).trim();
        return new StackTraceStart(className, message);
    }

    public static StackTraceLine parseStackTraceLine(String line) {
        if (line == null) {
            return null;
        }
        Matcher matcher = STACK_TRACE_LINE_PATTERN.matcher(line);
        if (!matcher.matches()) {
            return null;
        }
        String classWithMethodName = matcher.group(1);
        int dotIndex = classWithMethodName.lastIndexOf('.');
        if (dotIndex == -1) {
            return null;
        }
        int lineNumber;
        try {
            lineNumber = Integer.parseInt(matcher.group(3));
        } catch (NumberFormatException e) {
            return null;
        }
        String className = classWithMethodName.substring(0, dotIndex);
        String methodName = classWithMethodName.substring(dotIndex + 1);
        String filename = matcher.group(2);
        StackTraceLine traceLine = new StackTraceLine(className, methodName, filename, lineNumber);
        return traceLine;
    }
}
