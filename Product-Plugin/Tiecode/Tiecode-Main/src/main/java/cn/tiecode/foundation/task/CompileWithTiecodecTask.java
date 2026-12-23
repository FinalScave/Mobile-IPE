package cn.tiecode.foundation.task;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.AbstractDiagnostic;
import com.rapid.api.logging.FileDiagnostic;
import com.rapid.api.logging.Logger;
import com.rapid.api.logging.URIDiagnostic;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.file.FileUtils;
import com.tiecode.setting.TiecodeSettingsBuilder;

import java.io.File;
import java.net.URI;
import java.util.List;

import cn.tiecode.compiler.TCCompiler;
import cn.tiecode.compiler.TCContext;
import cn.tiecode.compiler.component.TCDiagnosticHandler;
import cn.tiecode.compiler.component.TCOptions;
import cn.tiecode.compiler.foundation.TCDiagnostic;
import cn.tiecode.compiler.foundation.TCLogLevel;
import cn.tiecode.foundation.project.TiecodeProject;

public abstract class CompileWithTiecodecTask<P extends TiecodeProject> extends TiecodeTask<P> {
    public final static String ID = "compileWithTiecodec";
    public final static String NAME = "编译结绳源文件";
    public final static String LINE_OBJ_NAME = "mapping.bin";

    public CompileWithTiecodecTask(ToolchainService tools) {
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
        //扫描源文件
        List<File> sourceFiles = project.scanCompileSources();
        //创建编译器实例
        TCOptions options = createBaseOptions();
        buildOptions(options);
        TCContext context = new TCContext(options);
        TCCompiler compiler = new TCCompiler(context);
        compiler.setDiagnosticHandler(new MyDiagnosticHandler());
        // 编译
        if (!compiler.compileFiles(sourceFiles)) {
            throw new RuntimeException("编译失败");
        }
        // 编译成功
        onCompileFinish(context);
    }

    private TCOptions createBaseOptions() {
        TCOptions options = new TCOptions();
        options.logLevel = getCompilerLogLevel();
        options.debug = variant.isDebug();
        options.sourceVersion = project.getSourceVersion();
        options.packageName = project.getNamespace();
        options.lineMapPath = getIntermediatePath(LINE_OBJ_NAME);
        options.outputDir = getIntermediatePath();
        return options;
    }

    private static TCLogLevel getCompilerLogLevel() {
        return Platform.getSharedPreferences().getBoolean(TiecodeSettingsBuilder.KEY_YELLOWERROR, true)
                ? TCLogLevel.WARNING
                : TCLogLevel.ERROR;
    }

    protected abstract void buildOptions(TCOptions options);

    protected abstract void onCompileFinish(TCContext context);

    class MyDiagnosticHandler implements TCDiagnosticHandler {

        @Override
        public void report(TCDiagnostic diagnostic) {
            if (!hasDiagnosticSource(diagnostic)) {
                logPlainDiagnostic(diagnostic);
                return;
            }
            logger.diagnostic(transDiagnostic(diagnostic));
        }
    }

    private boolean hasDiagnosticSource(TCDiagnostic diagnostic) {
        return diagnostic != null
                && diagnostic.uri != null
                && diagnostic.range != null
                && diagnostic.range.start != null;
    }

    private void logPlainDiagnostic(TCDiagnostic diagnostic) {
        String message = diagnostic == null || diagnostic.message == null ? "" : diagnostic.message;
        TCLogLevel level = diagnostic == null ? null : diagnostic.level;
        if (level == null) {
            logger.error(message);
            return;
        }
        switch (level) {
            case INFO:
                logger.info(message);
                break;
            case WARNING:
                logger.warning(message);
                break;
            case ERROR:
            case FATAL:
                logger.error(message);
                break;
            default:
                logger.info(message);
                break;
        }
    }

    private com.rapid.api.logging.Diagnostic<?> transDiagnostic(TCDiagnostic diagnostic) {
        AbstractDiagnostic<?> result = createQiplatDiagnostic(diagnostic);
        result.setLineNumber(diagnostic.range.start.line + 1);
        result.setColumnNumber(diagnostic.range.start.column + 1);
        result.setName(getDiagnosticName(diagnostic.uri));
        if (diagnostic.level == null) {
            result.setKind(com.rapid.api.logging.Diagnostic.KIND_ERROR);
            result.setMessage(diagnostic.message);
            return result;
        }
        switch (diagnostic.level) {
            case INFO:
                result.setKind(com.rapid.api.logging.Diagnostic.KIND_NOTE);
                result.setMessage("信息: " + diagnostic.message);
                break;
            case WARNING:
                result.setKind(com.rapid.api.logging.Diagnostic.KIND_WARNING);
                result.setMessage("警告: " + diagnostic.message);
                break;
            case ERROR:
            case FATAL:
                result.setKind(com.rapid.api.logging.Diagnostic.KIND_ERROR);
                result.setMessage("错误: " + diagnostic.message);
                break;
            default:
                result.setKind(com.rapid.api.logging.Diagnostic.KIND_NOTE);
                result.setMessage(diagnostic.message);
                break;
        }
        return result;
    }

    private String getDiagnosticName(URI uri) {
        String path = uri.getPath();
        if (path == null || path.isEmpty()) {
            return uri.toString();
        }
        return "../" + FileUtils.getFileName(path);
    }

    private AbstractDiagnostic<?> createQiplatDiagnostic(TCDiagnostic diagnostic) {
        URI uri = diagnostic.uri;
        if (uri != null && "file".equals(uri.getScheme())) {
            FileDiagnostic fileDiagnostic = new FileDiagnostic();
            fileDiagnostic.setSource(new File(uri));
            return fileDiagnostic;
        } else {
            URIDiagnostic uriDiagnostic = new URIDiagnostic();
            uriDiagnostic.setSource(uri);
            return uriDiagnostic;
        }
    }
}
