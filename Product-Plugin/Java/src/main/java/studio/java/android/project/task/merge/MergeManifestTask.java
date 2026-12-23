package studio.java.android.project.task.merge;

import androidx.collection.ArraySet;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;
import com.rapid.toolchain.android.manifest.ManifestMerger2;
import com.rapid.toolchain.android.manifest.MergingReport;

import java.io.File;
import java.util.Set;

import studio.java.android.project.AndroidProject;
import studio.java.android.project.task.AndroidTask;
import studio.java.api.project.dependency.DependencyScope;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;

public class MergeManifestTask extends AndroidTask {
    public final static String ID = "mergeManifest";
    public final static String NAME = "合并清单文件";
    public final static String MANIFEST_NAME = "AndroidManifest.xml";

    private File projectManifestFile;
    private File mergedManifestFile;
    private Set<File> manifestFiles;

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
        this.projectManifestFile = this.project.getManifestFile();
        this.mergedManifestFile = new File(getIntermediatePath(MANIFEST_NAME));
        this.manifestFiles = scanExtraManifestFiles();
        if (!mergedManifestFile.exists() || projectManifestFile.lastModified() > mergedManifestFile.lastModified()) {
            setState(TaskState.PREPARE);
            return;
        }
        if (manifestFiles.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            for (File manifestFile : manifestFiles) {
                if (manifestFile.lastModified() > mergedManifestFile.lastModified()) {
                    setState(TaskState.PREPARE);
                    return;
                }
            }
            setState(TaskState.UP_TO_DATE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        File[] files = manifestFiles.toArray(new File[0]);
        ManifestMerger2.Invoker<?> invoker = ManifestMerger2.newMerger(
                projectManifestFile,
                logger,
                ManifestMerger2.MergeType.APPLICATION
        ).addLibraryManifests(files);
        invoker.setOverride(ManifestMerger2.SystemProperty.PACKAGE,
                project.defaultConfigModel.applicationId);
        invoker.setOverride(ManifestMerger2.SystemProperty.MIN_SDK_VERSION,
                String.valueOf(project.defaultConfigModel.minSdkVersion));
        invoker.setOverride(ManifestMerger2.SystemProperty.TARGET_SDK_VERSION,
                String.valueOf(project.defaultConfigModel.targetSdkVersion));
        invoker.setVerbose(false);
        if (project.isAppModule()) {
            invoker.setPlaceHolderValue("${applicationId}", project.defaultConfigModel.applicationId);
        }
        try {
            MergingReport report = invoker.merge();
            if (report.getResult().isError()) {
                report.log(logger);
                throw new RuntimeException("Merge manifests error");
            }
            if (report.getMergedDocument().isPresent()) {
                FileUtils.writeFile(report.getMergedDocument().get().prettyPrint(), mergedManifestFile);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private Set<File> scanExtraManifestFiles() {
        Set<File> result = new ArraySet<>();
        project.getDependencyHandler().accept(new DependencyVisitor2() {
            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                if (dependency.getScope() == DependencyScope.COMPILE_ONLY
                        || dependency.getScope() == DependencyScope.RUNTIME
                        || dependency.getScope() == DependencyScope.TEST) {
                    return;
                }
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                if (libraryFiles == null) {
                    return;
                }
                for (LibraryFile libraryFile : libraryFiles) {
                    if (libraryFile.isAar()) {
                        File file = libraryFile.getManifestFile();
                        if (file.exists()) {
                            result.add(file);
                        }
                    }
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                AndroidProject dependsProject = (AndroidProject) dependency.getProject();
                File file = dependsProject.getManifestFile();
                if (file.exists()) {
                    result.add(file);
                }
                dependsProject.getDependencyHandler().accept(this);
            }
        });
        return result;
    }
}
