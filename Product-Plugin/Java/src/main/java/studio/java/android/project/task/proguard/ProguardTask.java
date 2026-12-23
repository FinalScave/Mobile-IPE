package studio.java.android.project.task.proguard;

import androidx.collection.ArraySet;

import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.OutputStreamLogger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.LogMessage;
import com.rapid.api.logging.Logger;
import com.rapid.api.logging.PrintListener;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.proguard.Proguard;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;

import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import proguard.ProGuard;
import studio.java.android.project.task.AndroidTask;
import studio.java.android.project.task.compile.CompileWithJavacTask;
import studio.java.android.project.task.resources.LinkResourcesTask;
import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.DependencyScope;
import studio.java.api.project.dependency.DependencyVisitor;
import studio.java.api.project.dependency.LibraryDependency;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.MavenDependency;
import studio.java.api.project.dependency.ProjectDependency;

/**
 * Proguard 混淆DEX任务
 */
public class ProguardTask extends AndroidTask {
    public final static String ID = "proguard";
    public final static String NAME = "混淆JVM字节码文件";

    private OutputStreamLogger streamLogger;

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
        this.streamLogger = new OutputStreamLogger();
        streamLogger.setPrintListener(new PrintListener() {
            @Override
            public void onPrintMessage(LogMessage message) {
                logger.info(message.getInfo());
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
        });
    }

    @Override
    public void execute() throws TaskInterruptError {
        PrintStream printStream = new PrintStream(streamLogger);
        PrintStream originOut = System.out;
        PrintStream originErr = System.err;
        System.setOut(printStream);
        System.setErr(printStream);
        ToolchainService service = Platform.getService(ServiceKeys.TOOLCHAIN);
        Proguard proguard = service.getTool(Tool.PROGUARD);
        AndroidSdk sdk = service.getTool(Tool.ANDROID_SDK);
        String[] commands = genProguardCommands(
                sdk.getAndroidJarPath(),
                proguard.getRulePath("proguard-android.txt")
        ).toArray(new String[0]);
        try {
            ProGuard.main(commands);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Proguard failed");
        } finally {
            printStream.close();
            System.setOut(originOut);
            System.setErr(originErr);
        }
    }

    private List<String> genProguardCommands(String sdkPath, String defaultRuleFilePath) {
        List<String> proguardCommands = new ArrayList<>();
        proguardCommands.add("-libraryjars");
        proguardCommands.add(sdkPath);
        //混淆规则文件
        proguardCommands.add("-include");
        Task linkResourcesTask = project.getTasks().getTask(LinkResourcesTask.ID);
        String aaptRulePath = linkResourcesTask.getOutputPath(LinkResourcesTask.PROGUARD_RULE);
        proguardCommands.add(aaptRulePath);
        //输入要混淆的jar/class
        Task compileJavaTask = project.getTasks().getTask(CompileWithJavacTask.ID);
        String classPath = compileJavaTask.getIntermediatePath();
        proguardCommands.add("-injars");
        proguardCommands.add(classPath);
        //输入依赖
        Set<File> allJarFiles = scanIncludeJars();
        for (File jarFile : allJarFiles) {
            proguardCommands.add("-injars");
            proguardCommands.add(jarFile.getPath());
        }
        //compileOnly的依赖
        Set<File> compileJarFiles = scanLibraryJars();
        for (File jarFile : compileJarFiles) {
            proguardCommands.add("-libraryjars");
            proguardCommands.add(jarFile.getPath());
        }
        proguardCommands.add("-outjars");
        proguardCommands.add(getIntermediatePath());
        proguardCommands.add("-printseeds");
        proguardCommands.add(getOutputPath("proguard.seeds.txt"));
        proguardCommands.add("-printusage");
        proguardCommands.add(getOutputPath("proguard.usage.txt"));
        proguardCommands.add("-printmapping");
        proguardCommands.add(getOutputPath("proguard.mapping.txt"));
        return proguardCommands;
    }

    private Set<File> scanIncludeJars() {
        Set<File> files = new ArraySet<>();
        project.getDependencyHandler().accept(new DependencyVisitor() {
            @Override
            public void visitMavenDependency(MavenDependency dependency) {
                if (dependency.getScope() != DependencyScope.COMPILE_ONLY) {
                    for (LibraryFile libraryFile : dependency.getLibraryFiles()) {
                        files.add(libraryFile.getJarFile());
                    }
                }
            }

            @Override
            public void visitLibraryDependency(LibraryDependency dependency) {
                if (dependency.getScope() != DependencyScope.COMPILE_ONLY) {
                    for (LibraryFile libraryFile : dependency.getLibraryFiles()) {
                        files.add(libraryFile.getJarFile());
                    }
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                if (dependency.getScope() != DependencyScope.COMPILE_ONLY) {
                    JavaProject dependsProject = dependency.getProject();
                    dependsProject.getDependencyHandler().accept(this);
                }
            }
        });
        return files;
    }

    private Set<File> scanLibraryJars() {
        Set<File> files = new ArraySet<>();
        project.getDependencyHandler().accept(new DependencyVisitor() {
            @Override
            public void visitMavenDependency(MavenDependency dependency) {
                if (dependency.getScope() == DependencyScope.COMPILE_ONLY) {
                    for (LibraryFile libraryFile : dependency.getLibraryFiles()) {
                        files.add(libraryFile.getJarFile());
                    }
                }
            }

            @Override
            public void visitLibraryDependency(LibraryDependency dependency) {
                if (dependency.getScope() == DependencyScope.COMPILE_ONLY) {
                    for (LibraryFile libraryFile : dependency.getLibraryFiles()) {
                        files.add(libraryFile.getJarFile());
                    }
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                if (dependency.getScope() == DependencyScope.COMPILE_ONLY) {
                    JavaProject dependsProject = dependency.getProject();
                    dependsProject.getDependencyHandler().accept(this);
                }
            }
        });
        return files;
    }
}
