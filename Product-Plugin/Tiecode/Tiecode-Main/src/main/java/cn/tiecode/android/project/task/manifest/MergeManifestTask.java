package cn.tiecode.android.project.task.manifest;

import androidx.collection.ArraySet;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.Logger;
import com.rapid.api.logging.URIDiagnostic;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.manifest.ManifestMergeParams;
import com.rapid.api.project.toolchain.android.manifest.ManifestMerger;
import com.rapid.framework.Rapid;
import com.rapid.util.android.LocaleUtils;
import com.tiecode.setting.android.AndroidSettingsBuilder;

import java.io.File;
import java.util.Set;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.CacheName;
import cn.tiecode.android.project.task.TiecodeAppTask;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.android.project.task.process.ProcessAarTask;
import cn.tiecode.android.project.task.resources.CompileAarResourcesTask;
import cn.tiecode.android.project.task.resources.CompileExtraResourcesTask;
import cn.tiecode.android.project.task.resources.CompileProjectResourcesTask;
import cn.tiecode.compiler.platform.android.AndroidLib;
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        AndroidCompileWithTiecodecTask.class,
        CompileProjectResourcesTask.class,
        CompileAarResourcesTask.class,
        CompileExtraResourcesTask.class,
})
public class MergeManifestTask extends TiecodeAppTask {
    public final static String ID = "mergeManifest";
    public final static String NAME = LocaleUtils.isChinese() ? "合并清单文件" : "Merge Manifests";

    public final static String MANIFEST_NAME = TiecodeAppProject.TARGET_MANIFEST_NAME;

    private File projectManifestFile;
    private File mergedManifestFile;
    private Set<File> manifestFiles;

    public MergeManifestTask(ToolchainService tools) {
        super(tools);
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        Task compileTiecodeTask = project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        projectManifestFile = new File(compileTiecodeTask.getIntermediatePath(TiecodeAppProject.TARGET_MANIFEST_NAME));
        mergedManifestFile = new File(getIntermediatePath(MANIFEST_NAME));
        if (!Rapid.getInstance().getSharedPreferences().getBoolean(AndroidSettingsBuilder.KEY_MANIFEST_MERGER, true)) {
            manifestFiles = new ArraySet<>();
        } else {
            manifestFiles = scanExtraManifestFiles();
        }

        if (mergedManifestFile.exists()) {
            mergedManifestFile.delete();
        }

        if (manifestFiles == null) {
            manifestFiles = new ArraySet<>();
        }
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
    public void execute() throws TaskInterruptError {
        ManifestMerger merger = getTool(Tool.MANIFEST_MERGER);
        ManifestMergeParams params = new ManifestMergeParams();
        params.libraryManifestFiles = manifestFiles.toArray(new File[0]);
        params.mainManifestFile = projectManifestFile;
        params.mergedManifestFile = mergedManifestFile;
        params.overrideMinSdk = String.valueOf(project.configModel.minSdk);
        params.overrideTargetSdk = String.valueOf(project.configModel.targetSdk);
        merger.merge(params, (logLevel, line) -> {
            switch (logLevel) {
                case WARNING:
                case ERROR:
                    printLogMessage(line);
                    break;
            }
            if (logLevel == Tool.LogLevel.ERROR) {
                throw new RuntimeException("合并清单文件错误");
            }
        });
    }

    private Set<File> scanExtraManifestFiles() {
        Set<File> manifestFiles = new ArraySet<>();

        String extractedAARPath = project.getTasks().getTask(ProcessAarTask.ID).getIntermediatePath();
        AndroidCompileWithTiecodecTask task =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        for (AndroidLib libFile : output.libs) {
            File file = libFile.file;
            if (file.getName().endsWith(".aar")) {
                String cacheName = CacheName.get(file.getPath());
                File extractedAARDir = new File(extractedAARPath, cacheName);
                File[] files = extractedAARDir.listFiles();
                if (files == null) continue;
                for (File resFile : files) {
                    if ("AndroidManifest.xml".equals(resFile.getName())) {
                        manifestFiles.add(resFile);
                    }
                }
            }
        }
        return manifestFiles;
    }

    protected void printLogMessage(String text) {
        if (text.contains("error:")) {
            try {
                int index = 0;
                String textRef = text;
                String sourcePath = textRef.substring(index, textRef.indexOf(':'));
                index = sourcePath.length() + 1;
                textRef = textRef.substring(index);
                String line = textRef.substring(0, textRef.indexOf(':'));
                int lineNum = Integer.parseInt(line);
                index = line.length() + 1;
                textRef = textRef.substring(index);
                URIDiagnostic diagnostic = new URIDiagnostic();
                diagnostic.setSource(new File(sourcePath).toURI());
                diagnostic.setName("..." + sourcePath.substring(sourcePath.lastIndexOf('/')));
                diagnostic.setLineNumber(lineNum);
                diagnostic.setMessage(textRef);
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
}
