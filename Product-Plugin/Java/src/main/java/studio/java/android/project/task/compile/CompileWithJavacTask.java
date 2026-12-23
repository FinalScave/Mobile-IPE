package studio.java.android.project.task.compile;

import androidx.collection.ArraySet;

import com.rapid.api.logging.FileDiagnostic;
import com.rapid.api.logging.OutputStreamLogger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.DefaultTaskExecutor;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskExecutor;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.LogMessage;
import com.rapid.api.logging.Logger;
import com.rapid.api.logging.PrintListener;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;

import org.openjdk.tools.javac.util.Context;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import studio.java.android.project.task.AndroidTask;
import studio.java.android.project.task.prepare.ResolveDebugToolsTask;
import studio.java.android.project.task.resources.LinkResourcesTask;
import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;
import studio.java.base.compiler.QiJavaCompiler;

public class CompileWithJavacTask extends AndroidTask {
    public final static String ID = "compileJava";
    public final static String NAME = "编译Java源文件";

    private OutputStreamLogger streamLogger;
    private Set<String> sourceFiles;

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
        //先构建依赖项目
        /*
        Set<ProjectDependency> projectDependencies = this.project.getDependencyHandler().getProjectDependencies();
        for (ProjectDependency dependency : projectDependencies) {
            JavaProject dependsProject = dependency.getProject();
            Task task = dependsProject.getTasks().getTask(CompileWithJavacTask.ID);
            TaskExecutor executor = new DefaultTaskExecutor(dependsProject, logger);
            executor.setProjectVariant(variant);
            if (executor.executeSync(task) != ExecutorResult.SUCCESS) {
                throw new RuntimeException("Bundle dependency project '"
                        + dependsProject.getName() + "' to lib failed");
            }
        }
         */

        this.streamLogger = new OutputStreamLogger();
        this.streamLogger.setPrintListener(new MyPrintListener());
        this.sourceFiles = scanSourceFiles();
        if (sourceFiles.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        Set<File> classPaths = new ArraySet<>();
        project.getDependencyHandler().accept(new DependencyVisitor2() {

            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                if (libraryFiles == null) {
                    return;
                }
                for (LibraryFile libraryFile : libraryFiles) {
                    classPaths.add(libraryFile.getJarFile());
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                JavaProject dependsProject = dependency.getProject();
                for (LibraryFile libraryFile : dependency.getLibraryFiles()) {
                    classPaths.add(libraryFile.getJarFile());
                }
                dependsProject.getDependencyHandler().accept(this);
            }
        });
        if (variant.isDebug()) {
            ResolveDebugToolsTask task =
                    (ResolveDebugToolsTask) project.getTasks().getTask(ResolveDebugToolsTask.ID);
            classPaths.add(task.getDebugJarFile());
        }
        AndroidSdk androidSdk = getTool(Tool.ANDROID_SDK);
        // JavaCompiler javac = getTool(Tool.JAVA_COMPILER);
        // JavacParams params = new JavacParams();

        //执行构建
        List<String> commands = genJavacCommands(classPaths,
                androidSdk.getAndroidJarPath(), androidSdk.getLambdaCorePath());

        try {
            Context context = new Context();
            InjectLoggerEvent event = null;
            if (variant.isDebug()) {
                event = new InjectLoggerEvent(context);
            }
            QiJavaCompiler.compile(commands, context, event, new PrintWriter(streamLogger));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    private List<String> genJavacCommands(Set<File> classPaths, String sdkPath, String lambdaCorePath) {
        String sourceVersion = project.compileOptionsModel.sourceCompatibility;
        if (Double.parseDouble(sourceVersion) >= 1.8) {
            sdkPath += (File.pathSeparator + lambdaCorePath);
        }
        List<String> javacCommands = new ArrayList<>();
        javacCommands.add("-nowarn");
        javacCommands.add("-bootclasspath");
        javacCommands.add(sdkPath);
        javacCommands.add("-source");
        javacCommands.add(sourceVersion);
        javacCommands.add("-target");
        javacCommands.add(project.compileOptionsModel.targetCompatibility);
        StringBuilder sb = new StringBuilder(getIntermediatePath());
        for (File classPath : classPaths) {
            sb.append(File.pathSeparator).append(classPath);
        }
        javacCommands.add("-cp");
        javacCommands.add(sb.toString());
        javacCommands.add("-d");
        javacCommands.add(getIntermediatePath());
        javacCommands.addAll(sourceFiles);
        return javacCommands;
    }

    private Set<String> scanSourceFiles() {
        Set<String> set = new ArraySet<>();
        File sourceDir = project.getJavaSourceDir();
        set.addAll(getJavaFiles(sourceDir, sourceDir.getPath()));
        Task task = project.getTasks().getTask(LinkResourcesTask.ID);
        File rJavaDir = task.getGeneratedDir();
        set.addAll(getJavaFiles(rJavaDir, rJavaDir.getPath()));
        return set;
    }

    private Set<String> getJavaFiles(File file, String relative) {
        Set<String> set = new ArraySet<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    set.addAll(getJavaFiles(child, relative));
                }
            }
        } else if (file.getName().endsWith(".java")) {
            String filePath = file.getPath();
            String shortPath = filePath.substring(relative.length());
            shortPath = shortPath.replace(".java", ".class");
            File compiledFile = new File(getIntermediatePath(), shortPath);
            if (compiledFile.exists()) {
                if (file.lastModified() > compiledFile.lastModified()) {
                    set.add(filePath);
                }
            } else {
                set.add(filePath);
            }
        }
        return set;
    }

    private void printJavacMessage(String text) {
        if (text.contains("错误:")) {
            int index = 0;
            String sourcePath = text.substring(index, text.indexOf(':'));
            index = sourcePath.length() + 1;
            text = text.substring(index);
            try {
                String line = text.substring(0, text.indexOf(':'));
                int lineNum = Integer.parseInt(line);
                index = line.length() + 1;
                text = text.substring(index);
                String error = text.substring(1);
                FileDiagnostic diagnostic = new FileDiagnostic();
                diagnostic.setSource(new File(sourcePath));
                diagnostic.setName("..." + sourcePath.substring(sourcePath.lastIndexOf('/')));
                diagnostic.setLineNumber(lineNum);
                diagnostic.setMessage(error);
                diagnostic.setKind(Diagnostic.KIND_ERROR);
                logger.diagnostic(diagnostic);
            } catch (Exception e) {
                e.printStackTrace();
                logger.error(text);
            }
        } else {
            logger.info(text);
        }
    }

    class MyPrintListener implements PrintListener {
        @Override
        public void onPrintMessage(LogMessage message) {
            printJavacMessage(message.getInfo());
        }

        @Override
        public void onPrintDiagnostic(Diagnostic<?> diagnostic) {
        }

        @Override
        public void onPrintTrace(Throwable throwable) {
        }

        /*
        @Override
        public void onClear(LogCategory category) {

        }
        */

        @Override
        public void onClearAll() {

        }
    }
}
