package cn.tiecode.android.project.task.compile;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.FileDiagnostic;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.PerformanceReporter;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;
import com.rapid.api.project.toolchain.java.JavaCompiler;
import com.rapid.api.project.toolchain.java.JavacParams;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.CacheName;
import cn.tiecode.android.project.task.TiecodeAppTask;
import cn.tiecode.android.project.task.process.ProcessAarTask;
import cn.tiecode.android.project.task.resources.LinkAppResourcesTask;
import cn.tiecode.compiler.component.TCSourceLine;
import cn.tiecode.compiler.component.TCSourceMapping;
import cn.tiecode.compiler.platform.android.AndroidLib;
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.foundation.task.DependOnTasks;
import cn.tiecode.foundation.util.MatchUtils;
import cn.tiecode.foundation.util.TCMappingUtils;

@DependOnTasks({
        AndroidCompileWithTiecodecTask.class,
        ProcessAarTask.class,
        LinkAppResourcesTask.class
})
public class CompileWithJavacTask extends TiecodeAppTask {
    public final static String ID = "compileWithJavac";
    private static final Pattern JAVAC_DIAGNOSTIC_PATTERN =
            Pattern.compile("^(.+?\\.java):(\\d+):\\s*(?:([^:\\r\\n]+):\\s*)?(.*)$", Pattern.CASE_INSENSITIVE);
    public final static String NAME = "编译到目标平台";

    public CompileWithJavacTask(ToolchainService tools) {
        super(tools);
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
    }

    @Override
    public void execute() throws TaskInterruptError {
        FileUtils.deleteChildren(new File(getIntermediatePath()));
        JavaCompiler javac = getTool(Tool.JAVA_COMPILER);
        AndroidSdk androidSdk = getTool(Tool.ANDROID_SDK);
        JavacParams params = new JavacParams();
        params.sourceVersion = javac.getCompilerVersion();
        params.targetVersion = javac.getCompilerVersion();
        params.bootClassPaths = Arrays.asList(androidSdk.getAndroidJarPath(), androidSdk.getLambdaCorePath());
        params.classPaths = scanClassPaths();
        params.outputPath = getIntermediatePath();
        params.options = new String[]{"-nowarn"};
        Task compileTiecodeTask = project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        File srcDir = new File(compileTiecodeTask.getIntermediatePath(TiecodeAppProject.TARGET_DIR_SRC));
        Set<String> srcJavaFiles = new HashSet<>();
        PerformanceReporter.getInstance().onBegin("javac.scanSrcJavaFiles");
        scanSrcJavaFiles(srcDir, srcJavaFiles);
        PerformanceReporter.getInstance().onEnd("javac.scanSrcJavaFiles");
        //scanGenJavaFiles(linkResTask.getGeneratedDir(), srcJavaFiles);
        params.inputJavaFiles = srcJavaFiles;
        PerformanceReporter.getInstance().onBegin("javac.compile");
        boolean success = javac.compile(params, ((logLevel, line) -> {
            printJavacMessage(line);
        }));
        PerformanceReporter.getInstance().onEnd("javac.compile");
        PerformanceReporter.getInstance().printPerformanceReport();
        if (!success) {
            throw new RuntimeException("编译到目标平台失败");
        }
    }

    private List<String> scanClassPaths() {
        List<String> classPaths = new ArrayList<>();
        AndroidCompileWithTiecodecTask compileTiecodeTask =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        Task processLibraryTask = project.getTasks().getTask(ProcessAarTask.ID);
        AndroidOutput output = compileTiecodeTask.getOutput();
        for (AndroidLib libFile : output.libs) {
            File file = libFile.file;
            if (file.getName().endsWith("jar")) {
                classPaths.add(file.getPath());
            } else {
                //处理aar
                String cacheName = CacheName.get(file.getPath());
                String aarDirPath = processLibraryTask.getIntermediatePath(cacheName);
                List<String> jarPaths = scanAarJars(new File(aarDirPath));
                classPaths.addAll(jarPaths);
            }
        }
        // ASM生成的R.class目录
        LinkAppResourcesTask linkAppResourcesTask = (LinkAppResourcesTask) project.getTasks().getTask(LinkAppResourcesTask.ID);
        classPaths.add(linkAppResourcesTask.getRClassDir());
        return classPaths;
    }

    private List<String> scanAarJars(File aarDir) {
        List<String> result = new LinkedList<>();
        for (File file : aarDir.listFiles()) {
            if (file.getName().endsWith(".jar")) {
                result.add(file.getPath());
            }
        }
        return result;
    }

    private void scanSrcJavaFiles(File file, Collection<String> result) {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    scanSrcJavaFiles(child, result);
                }
            }
        } else if (file.getName().endsWith(".java")) {
            result.add(file.getPath());
        }
    }

    private void scanGenJavaFiles(File file, Collection<String> result) {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    scanGenJavaFiles(child, result);
                }
            }
        } else {
            result.add(file.getPath());
        }
    }

    private void printJavacMessage(String text) {
        TCSourceMapping maps = project.getSourceMapping();
        JavacDiagnosticLine diagnosticLine = parseJavacDiagnosticLine(text);
        if (diagnosticLine == null) {
            if (!isJavacNote(text)) {
                logger.error(processJavacMessage(text, maps));
            }
            return;
        }
        if (maps == null) {
            printJavaDiagnostic(text, diagnosticLine.kind);
            return;
        }
        try {
            TCSourceLine sourceLine = maps.getSourceLine(diagnosticLine.outputFileName, diagnosticLine.lineNumber);
            if (!TCMappingUtils.isValidSourceLine(sourceLine)) {
                printJavaDiagnostic(processJavacMessage(text, maps), diagnosticLine.kind);
                return;
            }
            FileDiagnostic diagnostic = new FileDiagnostic();
            diagnostic.setMessage(MatchUtils.processJavaMsg(diagnosticLine.message, maps));
            diagnostic.setKind(diagnosticLine.kind);
            File sourceFile = new File(sourceLine.path);
            diagnostic.setSource(sourceFile);
            diagnostic.setName("../" + sourceFile.getName());
            diagnostic.setLineNumber(sourceLine.line);
            diagnostic.setColumnNumber(1);
            logger.diagnostic(diagnostic);
        } catch (Exception e) {
            e.printStackTrace();
            printJavaDiagnostic(processJavacMessage(text, maps), diagnosticLine.kind);
        }
    }

    private String processJavacMessage(String text, TCSourceMapping maps) {
        if (maps == null) {
            return text;
        }
        return MatchUtils.processJavaMsg(text, maps);
    }

    private JavacDiagnosticLine parseJavacDiagnosticLine(String text) {
        if (text == null) {
            return null;
        }
        Matcher matcher = JAVAC_DIAGNOSTIC_PATTERN.matcher(text.trim());
        if (!matcher.matches()) {
            return null;
        }
        try {
            String javaPath = matcher.group(1);
            int lineNumber = Integer.parseInt(matcher.group(2));
            int kind = parseJavacDiagnosticKind(matcher.group(3));
            String message = matcher.group(4);
            return new JavacDiagnosticLine(TCMappingUtils.getOutputFileName(javaPath), lineNumber, kind, message);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseJavacDiagnosticKind(String kind) {
        if (kind == null) {
            return Diagnostic.KIND_ERROR;
        }
        String normalized = kind.trim().toLowerCase(Locale.ROOT);
        if (normalized.contains("warning") || normalized.contains("\u8b66\u544a")) {
            return Diagnostic.KIND_WARNING;
        }
        if (normalized.contains("note") || normalized.contains("\u6ce8")) {
            return Diagnostic.KIND_NOTE;
        }
        return Diagnostic.KIND_ERROR;
    }

    private boolean isJavacNote(String text) {
        if (text == null) {
            return true;
        }
        String normalized = text.trim().toLowerCase(Locale.ROOT);
        return normalized.startsWith("note:") || normalized.startsWith("\u6ce8:");
    }

    private void printJavaDiagnostic(String text, int kind) {
        if (kind == Diagnostic.KIND_WARNING || kind == Diagnostic.KIND_MANDATORY_WARNING) {
            logger.warning(text);
        } else if (kind == Diagnostic.KIND_NOTE) {
            logger.info(text);
        } else {
            logger.error(text);
        }
    }

    private static class JavacDiagnosticLine {
        final String outputFileName;
        final int lineNumber;
        final int kind;
        final String message;

        JavacDiagnosticLine(String outputFileName, int lineNumber, int kind, String message) {
            this.outputFileName = outputFileName;
            this.lineNumber = lineNumber;
            this.kind = kind;
            this.message = message;
        }
    }

}
