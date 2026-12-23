package studio.java.android.project;

import com.rapid.api.project.task.DefaultTaskExecutor;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskExecutor;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import studio.java.android.project.config.BuildAARConfig;
import studio.java.android.project.config.BuildQiPluginConfig;
import studio.java.android.project.config.DebugBuildConfig;
import studio.java.android.project.config.DebugQiPluginConfig;
import studio.java.android.project.config.DebugRunConfig;
import studio.java.android.project.config.ReleaseBuildConfig;
import studio.java.android.project.config.ReleaseRunConfig;
import studio.java.android.project.gradle.AndroidBuildGradleProcessor;
import studio.java.android.project.model.CompileOptionsModel;
import studio.java.android.project.model.DefaultConfigModel;
import studio.java.android.project.model.SigningConfigModel;
import studio.java.android.project.task.aidl.AIDLTask;
import studio.java.android.project.task.build.GenerateAPKTask;
import studio.java.android.project.task.build.GenerateQiPluginTask;
import studio.java.android.project.task.build.PreBuildTask;
import studio.java.android.project.task.bundle.BundleAARTask;
import studio.java.android.project.task.bundle.BundlePackageLibTask;
import studio.java.android.project.task.compile.CompileWithJavacTask;
import studio.java.android.project.task.dex.DexClassWithD8Task;
import studio.java.android.project.task.dex.DexJarWithD8Task;
import studio.java.android.project.task.dex.MergeDexWithD8Task;
import studio.java.android.project.task.merge.MergeJavaResourcesTask;
import studio.java.android.project.task.merge.MergeManifestTask;
import studio.java.android.project.task.merge.MergeNativeLibTask;
import studio.java.android.project.task.prepare.ResolveDebugToolsTask;
import studio.java.android.project.task.resources.CompileAarResourcesTask;
import studio.java.android.project.task.resources.CompileProjectResourcesTask;
import studio.java.android.project.task.resources.LinkResourcesTask;
import studio.java.android.project.task.sign.SignAPKTask;
import studio.java.android.project.task.zipalign.ZipAlignTask;
import studio.java.api.project.JavaProject;
import studio.java.base.project.BaseJavaProject;
import studio.java.base.project.config.CleanProjectRunConfig;
import studio.java.base.project.gradle.GradleProcessor;
import studio.java.base.project.task.clean.CleanBuildTask;

public class AndroidProject extends BaseJavaProject {
    public DefaultConfigModel defaultConfigModel = new DefaultConfigModel();
    public SigningConfigModel signingConfigModel = new SigningConfigModel();
    public CompileOptionsModel compileOptionsModel = new CompileOptionsModel();

    private boolean isAppModule;

    @Override
    public GradleProcessor getBuildGradleProcessor() {
        return new AndroidBuildGradleProcessor(this);
    }

    @Override
    public void doModuleInitialize() {
        checkModuleState();
    }

    @Override
    public void doLastInitialize() {
        for (JavaProject subProject : subProjects) {
            if (subProject instanceof AndroidProject) {
                AndroidProject androidProject = (AndroidProject) subProject;
                Logger logger = getRootProject().getLogger();
                Task task = androidProject.getTasks().getTask(CompileProjectResourcesTask.ID);
                TaskExecutor executor = new DefaultTaskExecutor(androidProject, logger);
                executor.setProjectVariant(getVariant());
                executor.executeSync(task);
            }
        }
    }

    @Override
    public void prepare() {
        addRunConfiguration(new DebugRunConfig(this));
        addRunConfiguration(new ReleaseRunConfig(this));
        addRunConfiguration(new DebugBuildConfig(this));
        addRunConfiguration(new ReleaseBuildConfig(this));
        addRunConfiguration(new BuildQiPluginConfig(this));
        addRunConfiguration(new DebugQiPluginConfig(this));
        addRunConfiguration(new BuildAARConfig(this));
        addRunConfiguration(new CleanProjectRunConfig(this));
    }

    @Override
    public List<Task> getDefaultTasks() {
        if (isAppModule) {
            return getAppTasks();
        } else {
            return getLibraryTasks();
        }
    }

    private List<Task> getAppTasks() {
        List<Task> tasks = new ArrayList<>();
        //基础任务
        CleanBuildTask cleanBuildTask = new CleanBuildTask();
        tasks.add(cleanBuildTask);
        //构建任务
        //预编译所依赖模块
        PreBuildTask preBuildTask = new PreBuildTask();
        tasks.add(preBuildTask);
        //合并
        MergeManifestTask mergeManifestTask = new MergeManifestTask();
        tasks.add(mergeManifestTask);
        MergeJavaResourcesTask mergeJavaResourcesTask = new MergeJavaResourcesTask();
        tasks.add(mergeJavaResourcesTask);
        MergeNativeLibTask mergeNativeLibTask = new MergeNativeLibTask();
        tasks.add(mergeNativeLibTask);
        //资源
        CompileProjectResourcesTask compileProjectResourcesTask = new CompileProjectResourcesTask();
        tasks.add(compileProjectResourcesTask);
        CompileAarResourcesTask compileAarResourcesTask = new CompileAarResourcesTask();
        tasks.add(compileAarResourcesTask);
        LinkResourcesTask linkResourcesTask = new LinkResourcesTask();
        tasks.add(linkResourcesTask);
        //编译
        ResolveDebugToolsTask resolveDebugToolsTask = new ResolveDebugToolsTask();
        tasks.add(resolveDebugToolsTask);
        AIDLTask aidlTask = new AIDLTask();
        tasks.add(aidlTask);
        CompileWithJavacTask compileWithJavacTask = new CompileWithJavacTask();
        tasks.add(compileWithJavacTask);
        //dex
        DexClassWithD8Task dexClassWithD8Task = new DexClassWithD8Task();
        tasks.add(dexClassWithD8Task);
        DexJarWithD8Task dexJarWithD8Task = new DexJarWithD8Task();
        tasks.add(dexJarWithD8Task);
        MergeDexWithD8Task mergeDexWithD8Task = new MergeDexWithD8Task();
        tasks.add(mergeDexWithD8Task);
        //build
        GenerateAPKTask generateAPKTask = new GenerateAPKTask();
        tasks.add(generateAPKTask);
        SignAPKTask signAPKTask = new SignAPKTask();
        tasks.add(signAPKTask);
        ZipAlignTask zipAlignTask = new ZipAlignTask();
        tasks.add(zipAlignTask);
        GenerateQiPluginTask generateQiPluginTask = new GenerateQiPluginTask();
        tasks.add(generateQiPluginTask);
        //构建依赖关系
        linkResourcesTask.dependsOn(preBuildTask, mergeManifestTask, compileProjectResourcesTask, compileAarResourcesTask);
        compileWithJavacTask.dependsOn(linkResourcesTask, resolveDebugToolsTask, aidlTask);
        dexClassWithD8Task.dependsOn(compileWithJavacTask);
        mergeDexWithD8Task.dependsOn(dexClassWithD8Task, dexJarWithD8Task);
        generateAPKTask.dependsOn(mergeNativeLibTask, mergeJavaResourcesTask, mergeDexWithD8Task);
        zipAlignTask.dependsOn(generateAPKTask);
        signAPKTask.dependsOn(zipAlignTask);
        generateQiPluginTask.dependsOn(generateAPKTask);
        return tasks;
    }

    private List<Task> getLibraryTasks() {
        List<Task> tasks = new ArrayList<>();
        //基础任务
        CleanBuildTask cleanBuildTask = new CleanBuildTask();
        tasks.add(cleanBuildTask);
        //构建任务
        //预编译
        PreBuildTask preBuildTask = new PreBuildTask();
        tasks.add(preBuildTask);
        //资源
        CompileProjectResourcesTask compileProjectResourcesTask = new CompileProjectResourcesTask();
        tasks.add(compileProjectResourcesTask);
        CompileAarResourcesTask compileAarResourcesTask = new CompileAarResourcesTask();
        tasks.add(compileAarResourcesTask);
        LinkResourcesTask linkResourcesTask = new LinkResourcesTask();
        tasks.add(linkResourcesTask);
        //编译
        BundlePackageLibTask bundlePackageLibTask = new BundlePackageLibTask();
        tasks.add(bundlePackageLibTask);
        BundleAARTask bundleAARTask = new BundleAARTask();
        tasks.add(bundleAARTask);
        ResolveDebugToolsTask resolveDebugToolsTask = new ResolveDebugToolsTask();
        tasks.add(resolveDebugToolsTask);
        AIDLTask aidlTask = new AIDLTask();
        tasks.add(aidlTask);
        CompileWithJavacTask compileWithJavacTask = new CompileWithJavacTask();
        tasks.add(compileWithJavacTask);
        //dex
        DexClassWithD8Task dexClassWithD8Task = new DexClassWithD8Task();
        tasks.add(dexClassWithD8Task);
        DexJarWithD8Task dexJarWithD8Task = new DexJarWithD8Task();
        tasks.add(dexJarWithD8Task);
        //构建依赖关系
        compileProjectResourcesTask.dependsOn(compileAarResourcesTask);
        linkResourcesTask.dependsOn(compileProjectResourcesTask);
        compileWithJavacTask.dependsOn(linkResourcesTask, aidlTask);
        dexClassWithD8Task.dependsOn(compileWithJavacTask);
        bundlePackageLibTask.dependsOn(compileWithJavacTask);
        bundleAARTask.dependsOn(bundlePackageLibTask, compileProjectResourcesTask);
        return tasks;
    }

    private void checkModuleState() {
        File gradleFile = getBuildGradleFile();
        if (!gradleFile.exists()) {
            this.isAppModule = false;
            return;
        }
        if (!getJavaSourceDir().exists()) {
            this.isAppModule = false;
            return;
        }
        try {
            String text = FileUtils.readFile(gradleFile);
            if (text.contains("'com.android.application'")) {
                this.isAppModule = true;
            }
        } catch (IOException ignore) {
        }
    }

    public File getAndroidResDir() {
        return getChildFile("src/main/res");
    }

    public File getAssetsDir() {
        return getChildFile("src/main/assets");
    }

    public File getJniLibsDir() {
        return getChildFile("src/main/jniLibs");
    }

    public File getManifestFile() {
        return getChildFile("src/main/AndroidManifest.xml");
    }

    public File getProguardFile() {
        File file = getChildFile("proguard-rules.pro");
        if (file.exists()) {
            return file;
        }
        return null;
    }

    public boolean isAppModule() {
        return isAppModule;
    }
}
