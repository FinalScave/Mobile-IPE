package studio.java.console.project.task.dex;

import android.os.Build;

import androidx.annotation.RequiresApi;

import com.android.tools.r8.CompilationFailedException;
import com.android.tools.r8.CompilationMode;
import com.android.tools.r8.D8;
import com.android.tools.r8.D8Command;
import com.android.tools.r8.Diagnostic;
import com.android.tools.r8.DiagnosticsHandler;
import com.android.tools.r8.DiagnosticsLevel;
import com.android.tools.r8.OutputMode;
import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import studio.java.console.project.task.JavaConsoleTask;

@RequiresApi(api = Build.VERSION_CODES.O)
public abstract class D8Task extends JavaConsoleTask {

    protected CompilationMode compilationMode;

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        this.compilationMode = (variant.isDebug() ? CompilationMode.DEBUG : CompilationMode.RELEASE);
    }

    public void dex(List<Path> classPath, List<Path> programFiles, Path outputDir) throws CompilationFailedException {
        File outputDirFile = new File(outputDir.toUri());
        if (!outputDirFile.exists()){
            outputDirFile.mkdirs();
        }
        D8Command.Builder builder = D8Command.builder(new D8DiagnosticHandler());
        if (classPath != null) {
            builder.addClasspathFiles(classPath);
        }
        builder.addLibraryFiles(getLibraryFiles());
        builder.addProgramFiles(programFiles);
        builder.setMinApiLevel(21);
        builder.setMode(compilationMode);
        builder.setOutput(outputDir, OutputMode.DexIndexed);
        D8.run(builder.build());
    }

    public void dexPerClassFile(List<Path> classPath, List<Path> programFiles, Path outputDir) throws CompilationFailedException {
        D8Command.Builder builder = D8Command.builder(new D8DiagnosticHandler());
        if (classPath != null) {
            builder.addClasspathFiles(classPath);
        }
        builder.addLibraryFiles(getLibraryFiles());
        builder.addProgramFiles(programFiles);
        builder.setMinApiLevel(21);
        builder.setMode(compilationMode);
        builder.setOutput(outputDir, OutputMode.DexFilePerClassFile);
        D8.run(builder.build());
    }

    private List<Path> getLibraryFiles() {
        List<Path> path = new ArrayList<>();
        AndroidSdk sdk = Platform.getService(ServiceKeys.TOOLCHAIN).getTool(Tool.ANDROID_SDK);
        path.add(Paths.get(sdk.getAndroidJarPath()));
        path.add(Paths.get(sdk.getLambdaCorePath()));
        return path;
    }

    public class D8DiagnosticHandler implements DiagnosticsHandler {
        @Override
        public void error(Diagnostic diagnostic) {
            logger.error(diagnostic.getDiagnosticMessage());
        }

        @Override
        public void warning(Diagnostic diagnostic) {
            //logger.postLog(new TieLogMessage(diagnostic.getDiagnosticMessage(), LogMessage.WARNING));
        }

        @Override
        public void info(Diagnostic diagnostic) {
            //logger.postLog(new TieLogMessage(diagnostic.getDiagnosticMessage()));
        }

        @Override
        public DiagnosticsLevel modifyDiagnosticsLevel(DiagnosticsLevel diagnosticsLevel, Diagnostic diagnostic) {
            //logger.info(diagnostic.getDiagnosticMessage());
            return null;
        }
    }
}
