package studio.java.console.project.task.dex;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import studio.java.R;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.JavaConsoleProject;
import studio.java.console.project.task.compile.CompileWithJavacTask;

/**
 * 普通DEX编译器生成DEX任务
 *
 * @author Scave
 */
public class DexClassWithDXTask extends DexTask {

    public final static String ID = "dexClass";

    private JavaConsoleProject project;
    private File classDir;
    private Set<File> compileSet;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.java_task_dex_class);
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        this.project = (JavaConsoleProject) project;
        Task javacTask = this.project.getTasks().getTask(CompileWithJavacTask.ID);
        String classPath = javacTask.getIntermediatePath();
        this.classDir = new File(classPath);
        this.compileSet = scanShouldCompileSet();
        if (compileSet.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            for (File classFile : compileSet) {
                String relativeName = FileUtils.relativePathNoSep(classFile, classDir);
                File outputFile = new File(getIntermediatePath(relativeName));
                dexFileToWrite(classFile.getPath(), outputFile);
            }
        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    private Set<File> scanShouldCompileSet() {
        Set<File> result = new HashSet<>();
        result.addAll(getClassFiles(classDir, classDir.getPath()));
        return result;
    }

    private List<File> getClassFiles(File file, String relative) {
        List<File> result = new LinkedList<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    result.addAll(getClassFiles(child, relative));
                }
            }
        } else if (file.getName().endsWith(".class")) {
            String filePath = file.getPath();
            String shortPath = filePath.substring(relative.length());
            shortPath = shortPath.replace(".class", ".dex");
            File compiledFile = new File(getIntermediatePath(), shortPath);
            if (compiledFile.exists()) {
                if (file.lastModified() > compiledFile.lastModified()) {
                    result.add(file);
                }
            } else {
                result.add(file);
            }
        }
        return result;
    }
}
