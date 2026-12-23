package cn.tiecode.foundation.task;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.zip.ZipUtils;

import java.io.File;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.foundation.util.FileSuffixesExt;

/**
 * 压缩任务
 */
public class ZipTask extends TiecodeTask<TiecodeProject> {
    private final static String ID = "packageLib";
    private final static String NAME = "制作绳包";

    public ZipTask(ToolchainService tools) {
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
        List<File> files = getFiles();
        if (files.size() == 0) {
            return;
        }
        try {
            String outputPath = getOutputPath(project.getName() + FileSuffixesExt.LIB_PACKAGE);
            ZipUtils.zipFiles(files, outputPath, new ZipUtils.ZipFileFilter() {
                @Override
                public boolean filter(File file) {
                    return isFilterFile(file);
                }
            });
            logger.info("绳包已生成至" + outputPath);
        } catch (IOException e) {
            e.printStackTrace();
            throw new TaskInterruptError(e);
        }
    }

    private List<File> getFiles() {
        List<File> result = new LinkedList<>();
        File[] files = project.getProjectDir().listFiles();
        if (files != null) {
            for (File file : files) {
                if (isRootUsableFile(file)) {
                    result.add(file);
                }
            }
        }
        return result;
    }

    private boolean isRootUsableFile(File file) {
        switch (file.getName()) {
            case "绳包":
            case "build":
            case ".cache":
            case ".git":
            case ".gitignore":
            case "project.json":
            case "LICENSE":
            case "README.md":
                return false;
            default:
                return true;
        }
    }

    private boolean isFilterFile(File file) {
        switch (file.getName()) {
            case "StartUp.t":
            case "初始代码.t":
                return true;
            default:
                return false;
        }
    }
}
