package cn.tiecode.android.util;

import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.FileDiagnostic;
import com.rapid.api.logging.URIDiagnostic;
import com.rapid.util.file.FileUtils;

import java.io.File;

import cn.tiecode.compiler.component.TCSourceLine;
import cn.tiecode.compiler.component.TCSourceMapping;
import cn.tiecode.foundation.util.TCMappingUtils;

public final class StackTraceRetracer {

    private StackTraceRetracer() {
    }

    public static FileDiagnostic createFileDiagnostic(StackTraceElement trace, TCSourceMapping mapping) {
        if (trace == null) {
            return null;
        }
        RetracedStackFrame frame = retrace(
                trace.getClassName(),
                trace.getMethodName(),
                trace.getFileName(),
                trace.getLineNumber(),
                mapping);
        if (frame == null) {
            return null;
        }
        FileDiagnostic diagnostic = new FileDiagnostic();
        fillDiagnostic(diagnostic, frame);
        diagnostic.setSource(new File(frame.sourceLine.path));
        return diagnostic;
    }

    public static URIDiagnostic createUriDiagnostic(StackTraceParser.StackTraceLine trace, TCSourceMapping mapping) {
        if (trace == null) {
            return null;
        }
        RetracedStackFrame frame = retrace(
                trace.className,
                trace.methodName,
                trace.filename,
                trace.lineNumber,
                mapping);
        if (frame == null) {
            return null;
        }
        URIDiagnostic diagnostic = new URIDiagnostic();
        fillDiagnostic(diagnostic, frame);
        diagnostic.setSource(new File(frame.sourceLine.path).toURI());
        return diagnostic;
    }

    private static RetracedStackFrame retrace(String className, String methodName, String fileName,
                                              int lineNumber, TCSourceMapping mapping) {
        if (className == null || methodName == null || fileName == null || lineNumber <= 0 || mapping == null) {
            return null;
        }
        int lastDot = className.lastIndexOf('.');
        if (lastDot == -1) {
            return null;
        }
        TCSourceLine sourceLine = mapping.getSourceLine(fileName, lineNumber);
        if (!TCMappingUtils.isValidSourceLine(sourceLine)) {
            return null;
        }
        String packageName = className.substring(0, lastDot);
        String simpleClassName = className.substring(lastDot + 1);
        String originalPackage = TCMappingUtils.getOriginalName(mapping, packageName);
        String originalClass = getOriginalClassName(mapping, simpleClassName);
        String originalMethod = TCMappingUtils.getOriginalName(mapping, methodName);
        return new RetracedStackFrame(sourceLine, originalPackage, originalClass, originalMethod);
    }

    private static String getOriginalClassName(TCSourceMapping mapping, String className) {
        int dollar = className.indexOf('$');
        if (dollar == -1) {
            return TCMappingUtils.getOriginalName(mapping, className);
        }
        String suffix = className.substring(dollar);
        String enclosingClassName = className.substring(0, dollar);
        return TCMappingUtils.getOriginalName(mapping, enclosingClassName) + suffix;
    }

    private static <T extends com.rapid.api.logging.AbstractDiagnostic<?>> void fillDiagnostic(
            T diagnostic, RetracedStackFrame frame) {
        diagnostic.setName(FileUtils.getFileName(frame.sourceLine.path));
        diagnostic.setKind(Diagnostic.KIND_ERROR);
        diagnostic.setLineNumber(frame.sourceLine.line);
        diagnostic.setMessage(createMessage(frame));
    }

    private static String createMessage(RetracedStackFrame frame) {
        String symbol = frame.packageName + "." + frame.className + "." + frame.methodName;
        if (frame.methodName.indexOf(':') == -1) {
            return "位于方法: " + symbol;
        }
        return "位于事件: " + symbol;
    }

    private static class RetracedStackFrame {
        final TCSourceLine sourceLine;
        final String packageName;
        final String className;
        final String methodName;

        RetracedStackFrame(TCSourceLine sourceLine, String packageName, String className, String methodName) {
            this.sourceLine = sourceLine;
            this.packageName = packageName;
            this.className = className;
            this.methodName = methodName;
        }
    }
}
