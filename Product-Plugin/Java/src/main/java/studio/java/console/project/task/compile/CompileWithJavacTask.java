package studio.java.console.project.task.compile;

import androidx.collection.ArraySet;

import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.OutputStreamLogger;
import com.rapid.api.logging.URIDiagnostic;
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
import com.rapid.util.file.FileUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.openjdk.tools.javac.util.Context;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import studio.java.R;
import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;
import studio.java.base.compiler.QiJavaCompiler;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.task.JavaConsoleTask;
import studio.java.console.project.task.bundle.BundlePackageLibTask;

public class CompileWithJavacTask extends JavaConsoleTask {
    public final static String ID = "compileJava";

    public final static String LAUNCH_CLASS_JSON = "launch-classes.json";

    private OutputStreamLogger streamLogger;
    private Set<String> sourceFiles;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.java_task_compile);
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        //先构建依赖项目
        Set<ProjectDependency> projectDependencies = this.project.getDependencyHandler().getProjectDependencies();
        for (ProjectDependency dependency : projectDependencies) {
            JavaProject dependsProject = dependency.getProject();
            Task task = dependsProject.getTasks().getTask(BundlePackageLibTask.ID);
            TaskExecutor executor = new DefaultTaskExecutor(dependsProject, logger);
            executor.setProjectVariant(variant);
            if (executor.executeSync(task) != ExecutorResult.SUCCESS) {
                throw new RuntimeException("Compile dependency project java source files failed");
            }
        }

        this.sourceFiles = scanSourceFiles();
        if (sourceFiles.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            this.streamLogger = new OutputStreamLogger();
            this.streamLogger.setPrintListener(new MyPrintListener());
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
                Task task = dependsProject.getTasks().getTask(BundlePackageLibTask.ID);
                classPaths.add(new File(task.getIntermediatePath(BundlePackageLibTask.BUNDLE_NAME)));
                dependsProject.getDependencyHandler().accept(this);
            }
        });
        ToolchainService service = Platform.getService(ServiceKeys.TOOLCHAIN);
        AndroidSdk androidSdk = service.getTool(Tool.ANDROID_SDK);
        //执行构建
        List<String> commands = genJavacCommands(classPaths,
                androidSdk.getAndroidJarPath(), androidSdk.getLambdaCorePath());
        try {
            Context context = new Context();
            FindMainMethodEvent event = new FindMainMethodEvent(context, project);
            QiJavaCompiler.compile(commands, context, event, new PrintWriter(streamLogger));
            List<String> launchClasses = event.getLaunchClasses();
            String jsonPath = getOutputPath(LAUNCH_CLASS_JSON);
            File jsonFile = new File(jsonPath);
            JSONArray array;
            if (jsonFile.exists()) {
                String text = FileUtils.readFile(jsonFile);
                array = new JSONArray(text);
            } else {
                array = new JSONArray();
            }
            for (String launchClass : launchClasses) {
                if (hasLaunchClass(array, launchClass)) {
                    continue;
                }
                array.put(launchClass);
            }
            FileUtils.writeFile(array.toString(), jsonPath);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    private boolean hasLaunchClass(JSONArray array, String className) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            String string = array.getString(i);
            if (string.equals(className)) {
                return true;
            }
        }
        return false;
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
        //set.addAll(getGenJavaFiles();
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
                URIDiagnostic diagnostic = new URIDiagnostic();
                diagnostic.setSource(new File(sourcePath).toURI());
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
        public void onPrintDiagnostic(Diagnostic diagnostic) {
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
