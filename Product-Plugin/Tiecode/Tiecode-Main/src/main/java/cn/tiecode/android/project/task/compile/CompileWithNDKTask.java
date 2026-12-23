package cn.tiecode.android.project.task.compile;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.Logger;
import com.rapid.api.logging.URIDiagnostic;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.toolchain.shell.ShellExecutor;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.define.PathDefine;
import cn.tiecode.android.project.task.TiecodeAppTask;
import cn.tiecode.android.util.NDKInstaller;
import cn.tiecode.compiler.component.TCSourceLine;
import cn.tiecode.compiler.component.TCSourceMapping;
import cn.tiecode.foundation.task.DependOnTasks;

/**
 * Native编译任务
 *
 * @author Scave
 */
@DependOnTasks({
        AndroidCompileWithTiecodecTask.class
})
public class CompileWithNDKTask extends TiecodeAppTask {
    public final static String ID = "compileNativeObj";
    public final static String NAME = "构建动态链接库";

    public CompileWithNDKTask(ToolchainService tools) {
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
        String jniPath = this.project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID)
                .getIntermediatePath(TiecodeAppProject.TARGET_DIR_JNI);
        if (new File(jniPath).exists()) {
            setState(TaskState.PREPARE);
        } else {
            setState(TaskState.NO_SOURCE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        if (!NDKInstaller.isNDKInstalled(Platform.getApplicationContext())) {
            throw new RuntimeException("当前未安装NDK，请先在结绳中文系列项目管理器插件设置页面安装NDK");
        }
        Task compileTiecodeTask = project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        String jniPath = compileTiecodeTask.getIntermediatePath(TiecodeAppProject.TARGET_DIR_JNI);
        File jniLibDir = new File(jniPath);
        if (!jniLibDir.exists()) {
            return;
        }
        List<String> commands = new ArrayList<>();
        commands.add(PathDefine.ndkPath + "/android-ndk-aide/ndk-build");
        commands.add("NDK_PROJECT_PATH=" + compileTiecodeTask.getIntermediatePath());
        commands.add("NDK_LIBS_OUT="
                + compileTiecodeTask.getIntermediatePath(TiecodeAppProject.TARGET_DIR_JNI_LIBS));
        commands.add("NDK_OUT="
                + getIntermediatePath());
        commands.add("NDK_DEBUG=0");
        //commands.add("-B");
        ShellExecutor executor = new ShellExecutor();
        executor.setCommands(commands);
        boolean success = executor.execute(new ShellExecutor.OnExecuteListener() {
            @Override
            public void onExecute(String line) {
                printMessage(line);
            }
        });
        if (!success) {
            throw new RuntimeException("构建动态链接库失败");
        }
    }

    private void printMessage(String message) {
        if (message.contains("error:")) {
            TCSourceMapping maps = project.getSourceMapping();
            String errorKey = ": error:";
            int left = message.indexOf(errorKey);
            String pathAndPos = message.substring(0, left);
            String errorMsg = message.substring(left + errorKey.length());
            int columnIndex = pathAndPos.lastIndexOf(":");
            String columnStr = pathAndPos.substring(columnIndex + 1);
            pathAndPos = pathAndPos.substring(0, columnIndex);
            int lineIndex = pathAndPos.lastIndexOf(":");
            String lineStr = pathAndPos.substring(lineIndex + 1);
            pathAndPos = pathAndPos.substring(0, lineIndex);
            int line = Integer.parseInt(lineStr);
            TCSourceLine sourceLine = maps.getSourceLine(pathAndPos, line);
            URIDiagnostic diagnostic = new URIDiagnostic();
            String originPath = sourceLine.path;
            diagnostic.setSource(URI.create(originPath));
            diagnostic.setName("../" + FileUtils.getFileName(originPath));
            if (sourceLine.line != 0) {
                diagnostic.setLineNumber(sourceLine.line);
            }
            diagnostic.setMessage(errorMsg);
            diagnostic.setKind(Diagnostic.KIND_ERROR);
            logger.diagnostic(diagnostic);
        } else {
            logger.info(message);
        }
    }
}
