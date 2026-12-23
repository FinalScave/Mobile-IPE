package cn.tiecode.android.project.task.dex;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

import cn.tiecode.android.project.task.resources.LinkAarResourcesTask;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        LinkAarResourcesTask.class
})
public class DexAarRClassWithD8Task extends D8Task {
    public final static String ID = "dexAarRClassWithD8";
    public final static String NAME = "编译依赖库资源ID到DEX";

    public DexAarRClassWithD8Task(ToolchainService tools) {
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
        LinkAarResourcesTask linkAarResourcesTask = (LinkAarResourcesTask) project.getTasks().getTask(LinkAarResourcesTask.ID);
        setState(linkAarResourcesTask.getState());
    }

    @Override
    public void execute() throws TaskInterruptError {
        FileUtils.deleteChildren(new File(getIntermediatePath()));
        LinkAarResourcesTask linkAarResourcesTask = (LinkAarResourcesTask) project.getTasks().getTask(LinkAarResourcesTask.ID);
        String classDirPath = linkAarResourcesTask.getRClassDir();
        Set<Path> programPaths = new HashSet<>();
        try {
            File classRoot = new File(classDirPath);
            scanClassFiles(classRoot, programPaths);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        dex(programPaths, null, null, null, Paths.get(getIntermediatePath()));
    }
}
