package studio.java.android.project.task.aidl;

import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.aidl.Aidl;
import com.rapid.api.project.toolchain.android.aidl.AidlCompileParams;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;
import com.rapid.toolchain.shell.ShellExecutor;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import studio.java.android.project.task.AndroidTask;

/**
 * AIDL任务
 *
 * @author Scave
 */
public class AIDLTask extends AndroidTask {
    public final static String ID = "compileAidl";
    public final static String NAME = "编译AIDL文件";

    private Set<File> aidlFiles;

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
        File aidlDir = project.getChildFile("src/main/aidl");
        if (aidlDir.exists()) {
            this.aidlFiles = getShouldCompileAIDLFiles(aidlDir);
            if (aidlFiles.size() == 0) {
                setState(TaskState.UP_TO_DATE);
            } else {
                setState(TaskState.PREPARE);
            }
        } else {
            setState(TaskState.NO_SOURCE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        AndroidSdk androidSdk = getTool(Tool.ANDROID_SDK);
        Aidl aidl = getTool(Tool.AIDL);
        AidlCompileParams params = new AidlCompileParams();
        String intermediatePath = getIntermediatePath();
        File outputDir = new File(intermediatePath);

        params.frameworkPath = androidSdk.getFrameworkAidlPath();
        params.genDir = intermediatePath;
        params.aidlFiles.addAll(aidlFiles);
        params.imports.addAll(getJavaFiles(outputDir));
        File javaSourceDir = project.getJavaSourceDir();
        params.imports.addAll(getJavaFiles(javaSourceDir));

        aidl.compile(params, (logLevel, line) -> {
            switch (logLevel) {
                case INFO:
                    logger.info(line);
                    break;
                case WARNING:
                    logger.warning(line);
                    break;
                default:
                    logger.error(line);
                    break;
            }
        });
    }

    /*
    private List<String> genAIDLCommands(String frameworkPath) {
        String intermediatePath = getIntermediatePath();
        File outputDir = new File(intermediatePath);
        List<String> aidlCommands = new ArrayList<>();
        aidlCommands.add("-p" + frameworkPath);
        aidlCommands.add("-o" + intermediatePath);
        for (File file : aidlFiles) {
            aidlCommands.add("-I" + file.getPath());
        }
        for (File file : getJavaFiles(outputDir)) {
            aidlCommands.add("-I" + file.getPath());
        }
        File javaSourceDir = project.getJavaSourceDir();
        for (File file : getJavaFiles(javaSourceDir)) {
            aidlCommands.add("-I" + file.getPath());
        }
        return aidlCommands;
    }
     */

    private Set<File> getShouldCompileAIDLFiles(File aidlDir) {
        Set<File> aidlFiles = new HashSet<>();
        aidlFiles.addAll(getShouldCompileAIDLFiles(aidlDir, aidlDir.getPath()));
        return aidlFiles;
    }

    private Set<File> getShouldCompileAIDLFiles(File file, String relative) {
        Set<File> aidlFiles = new HashSet<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    aidlFiles.addAll(getShouldCompileAIDLFiles(child, relative));
                }
            }
        } else if (file.getName().endsWith(".aidl")) {
            String path = file.getPath();
            String compiledName = path.substring(relative.length(), path.length() - 5) + ".java";
            File compiledFile = new File(getIntermediatePath(), compiledName);
            if (!compiledFile.exists()) {
                aidlFiles.add(file);
            }
        }
        return aidlFiles;
    }

    private Set<File> getJavaFiles(File file) {
        Set<File> javaFiles = new HashSet<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    javaFiles.addAll(getJavaFiles(child));
                }
            }
        } else if (file.getName().endsWith(".java")) {
            javaFiles.add(file);
        }
        return javaFiles;
    }
}
