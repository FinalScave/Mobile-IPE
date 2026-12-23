package cn.tiecode.foundation.util;

import cn.tiecode.compiler.component.TCSourceLine;
import cn.tiecode.compiler.component.TCSourceMapping;

public final class TCMappingUtils {

    private TCMappingUtils() {
    }

    public static boolean isValidSourceLine(TCSourceLine sourceLine) {
        return sourceLine != null
                && sourceLine.line > 0
                && sourceLine.path != null
                && !sourceLine.path.isEmpty();
    }

    public static String getOutputFileName(String path) {
        if (path == null) {
            return null;
        }
        int separator = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        if (separator == -1) {
            return path;
        }
        return path.substring(separator + 1);
    }

    public static String getOriginalName(TCSourceMapping mapping, String name) {
        if (name == null || mapping == null) {
            return name;
        }
        String originalName = mapping.getOriginalName(name);
        if (originalName == null) {
            return name;
        }
        return originalName;
    }
}
