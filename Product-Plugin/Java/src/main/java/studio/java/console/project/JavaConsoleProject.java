package studio.java.console.project;

import com.rapid.api.project.task.Task;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import studio.java.base.project.BaseJavaProject;
import studio.java.base.project.config.CleanProjectRunConfig;
import studio.java.base.project.gradle.GradleProcessor;
import studio.java.base.project.task.clean.CleanBuildTask;
import studio.java.console.project.config.BuildArtifactConfig;
import studio.java.console.project.config.RunInConsoleConfig;
import studio.java.console.project.gradle.JavaBuildGradleProcessor;
import studio.java.console.project.model.CompileOptionsModel;
import studio.java.console.project.model.ConfigModel;
import studio.java.console.project.task.build.BuildDalvikArtifactTask;
import studio.java.console.project.task.build.BuildJvmArtifactTask;
import studio.java.console.project.task.bundle.BundlePackageLibTask;
import studio.java.console.project.task.compile.CompileWithJavacTask;
import studio.java.console.project.task.dex.DexClassWithD8Task;
import studio.java.console.project.task.dex.DexJarWithD8Task;
import studio.java.console.project.task.dex.MergeDexWithD8Task;
import studio.java.console.project.task.merge.MergeJavaResourcesTask;

public class JavaConsoleProject extends BaseJavaProject {

    public ConfigModel configModel = new ConfigModel();
    public CompileOptionsModel compileOptionsModel = new CompileOptionsModel();
    private boolean isJavaModule;

    @Override
    public void prepare() {
        addRunConfiguration(new RunInConsoleConfig(this));
        addRunConfiguration(new BuildArtifactConfig(this));
        addRunConfiguration(new CleanProjectRunConfig(this));
    }

    @Override
    public List<Task> getDefaultTasks() {
        List<Task> tasks = new ArrayList<>();
        //基础任务
        CleanBuildTask cleanBuildTask = new CleanBuildTask();
        tasks.add(cleanBuildTask);
        //构建任务
        //合并
        MergeJavaResourcesTask mergeJavaResourcesTask = new MergeJavaResourcesTask();
        tasks.add(mergeJavaResourcesTask);
        //编译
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
        BuildJvmArtifactTask buildJvmArtifactTask = new BuildJvmArtifactTask();
        tasks.add(buildJvmArtifactTask);
        BuildDalvikArtifactTask buildDalvikArtifactTask = new BuildDalvikArtifactTask();
        tasks.add(buildDalvikArtifactTask);
        BundlePackageLibTask bundlePackageLibTask = new BundlePackageLibTask();
        tasks.add(bundlePackageLibTask);
        //构建依赖关系
        dexClassWithD8Task.dependsOn(compileWithJavacTask);
        mergeDexWithD8Task.dependsOn(dexClassWithD8Task, dexJarWithD8Task);
        buildDalvikArtifactTask.dependsOn(mergeJavaResourcesTask, mergeDexWithD8Task);
        buildJvmArtifactTask.dependsOn(mergeJavaResourcesTask, compileWithJavacTask);
        bundlePackageLibTask.dependsOn(mergeJavaResourcesTask, compileWithJavacTask);
        return tasks;
    }

    @Override
    public GradleProcessor getBuildGradleProcessor() {
        return new JavaBuildGradleProcessor(this);
    }

    @Override
    public void doModuleInitialize() {
        checkModuleState();
    }

    @Override
    public void doLastInitialize() {

    }

    public void checkModuleState() {
        File gradleFile = getBuildGradleFile();
        if (!gradleFile.exists()) {
            this.isJavaModule = false;
            return;
        }
        if (!getJavaSourceDir().exists()) {
            this.isJavaModule = false;
            return;
        }
        try {
            String text = FileUtils.readFile(gradleFile);
            if (text.contains("'java'")) {
                this.isJavaModule = true;
            }
        } catch (IOException ignore) {
        }
    }

    public boolean isJavaModule() {
        return isJavaModule;
    }
}
