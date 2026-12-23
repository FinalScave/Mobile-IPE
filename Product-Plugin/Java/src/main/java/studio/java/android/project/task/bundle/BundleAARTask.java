package studio.java.android.project.task.bundle;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;
import com.rapid.util.zip.ZipUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

import studio.java.android.project.task.AndroidTask;
import studio.java.android.project.task.resources.LinkResourcesTask;

/**
 * 将模块构建为aar的任务
 * <p>
 * 注意：本Task不会打包不同module至同一个aar文件，也不会包含依赖库的代码
 * aar内仅包含此module的代码与资源
 */
public class BundleAARTask extends AndroidTask {
    public final static String ID = "bundleAAR";
    public final static String NAME = "打包为AAR";
    public final static String BUNDLE_AAR_NAME = "lib.aar";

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
        // 缓存consumer-rules.pro
        try {
            FileUtils.copyFile(
                    project.getChildFile("consumer-rules.pro").getAbsolutePath(),
                    getIntermediatePath("proguard.txt")
            );
        } catch (IOException ignored) {
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            Collection<File> files = new ArrayList<>();
            files.add(new File(
                    getDependencyTask(BundlePackageLibTask.ID)
                            .getIntermediatePath(BundlePackageLibTask.BUNDLE_JAR_NAME)
            ));
            files.add(project.getManifestFile());
            files.add(project.getAssetsDir());
            files.add(project.getJniLibsDir());
            files.add(project.getAndroidResDir());
            files.add(new File(getIntermediatePath("proguard.txt")));
            //TODO aar下的libs文件夹的打包机制
            //files.add(project.getChildFile("libs"));
            files.add(
                    new File(getDependencyTask(LinkResourcesTask.ID).getIntermediatePath("public.txt"))
            );
            files.add(
                    new File(getDependencyTask(LinkResourcesTask.ID).getIntermediatePath("R.txt"))
            );
            ZipUtils.zipFiles(files, getAARPath(),
                    file -> {
                        if (file == null) {
                            return true;
                        }
                        if (!file.exists()) {
                            return true;
                        }
                        if (!file.isDirectory()) {
                            return false;
                        }
                        File[] childFiles = file.listFiles();
                        if (childFiles == null) {
                            return true;
                        }
                        if (childFiles.length == 0) {
                            return true;
                        }
                        return false;
                    });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String getAARPath() {
        return getIntermediatePath(BUNDLE_AAR_NAME);
    }
}
