package studio.java.android.project.task.resources;

import androidx.collection.ArraySet;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.aapt.Aapt2;
import com.rapid.api.project.toolchain.android.aapt.Aapt2LinkParams;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;
import com.rapid.util.crypto.SecurityUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import studio.java.android.project.AndroidProject;
import studio.java.android.project.task.merge.MergeManifestTask;
import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.DependencyVisitor;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryDependency;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.MavenDependency;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;

public class LinkResourcesTask extends AAPT2Task {

    public final static String ID = "linkResources";
    public final static String NAME = "链接资源文件";

    public final static String RES_APK_NAME = "res.ap_";
    public final static String PROGUARD_RULE = "aapt_rules.txt";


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
        //先构建依赖项目
        /*
        Set<ProjectDependency> projectDependencies = this.project.getDependencyHandler().getProjectDependencies();
        for (ProjectDependency dependency : projectDependencies) {
            JavaProject dependsProject = dependency.getProject();
            Task task = dependsProject.getTasks().getTask(CompileProjectResourcesTask.ID);
            TaskExecutor executor = new DefaultTaskExecutor(dependsProject, logger);
            executor.setProjectVariant(variant);
            if (executor.executeSync(task) != ExecutorResult.SUCCESS) {
                throw new RuntimeException("Link dependency project resources failed");
            }
        }
         */

        File resApkFile = new File(getIntermediatePath(RES_APK_NAME));
        if (!resApkFile.exists()) {
            setState(TaskState.PREPARE);
            return;
        }
        Task compileAarTask = this.project.getTasks().getTask(CompileAarResourcesTask.ID);
        Task compileProjectTask = this.project.getTasks().getTask(CompileProjectResourcesTask.ID);
        if (compileAarTask.getState() == TaskState.UP_TO_DATE
                && compileProjectTask.getState() == TaskState.UP_TO_DATE) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError, RuntimeException {
        AndroidSdk androidSdk = getTool(Tool.ANDROID_SDK);
        tools.checkToolAndInstall(androidSdk, () -> logger.info("安装Android SDK..."));

        Task mergeManifestTask = project.getTasks().getTask(MergeManifestTask.ID);
        Set<String> compiledResSet = new ArraySet<>();
        Set<String> extraPkgNames = new ArraySet<>();
        scanAarCompiledResources(compiledResSet, extraPkgNames);
        scanProjectCompiledResources(compiledResSet);

        Aapt2 aapt2 = getTool(Tool.AAPT2);
        Aapt2LinkParams params = new Aapt2LinkParams();
        params.sdkPath = androidSdk.getAndroidJarPath();
        params.outputApkPath = getIntermediatePath(RES_APK_NAME);
        params.outputRJavaDir = getGeneratedDir().getPath();
        params.minSdkVersion = String.valueOf(project.defaultConfigModel.minSdkVersion);
        params.targetSdkVersion = String.valueOf(project.defaultConfigModel.targetSdkVersion);
        params.versionCode = String.valueOf(project.defaultConfigModel.versionCode);
        params.versionName = String.valueOf(project.defaultConfigModel.versionName);

        if (mergeManifestTask != null) {
            params.inputManifestPath = mergeManifestTask.getIntermediatePath(MergeManifestTask.MANIFEST_NAME);
        } else {
            params.inputManifestPath = project.getChildFile("src/main/AndroidManifest.xml").getPath();
        }
        params.inputFlatFiles = compiledResSet;

        Set<String> assetsDirs = new ArraySet<>();
        scanProjectAssetsDirs(project, assetsDirs);
        params.inputAssetsDirs = assetsDirs;

        params.extraPackages = extraPkgNames;
        params.options = new String[]{"--auto-add-overlay", "--no-version-vectors"};
        int exitCode = aapt2.link(params, ((logLevel, line) -> printAAPT2Message(line)));
        if (exitCode != 0) {
            throw new RuntimeException("链接资源文件错误");
        }
    }

    /*
    private List<String> genLinkCommands(String sdkPath) {
        List<String> commands = new ArrayList<>();
        commands.add("link");
        Set<String> compiledResSet = new ArraySet<>();
        Set<String> extraPkgNames = new ArraySet<>();
        scanAarCompiledResources(compiledResSet, extraPkgNames);
        scanProjectCompiledResources(compiledResSet);
        for (String compiledRes : compiledResSet) {
            commands.add("-R");
            commands.add(compiledRes);
        }
        commands.add("-I");
        commands.add(sdkPath);
        commands.add("--auto-add-overlay");
        commands.add("-o");
        commands.add(getIntermediatePath(RES_APK_NAME));
        commands.add("--manifest");
        MergeManifestTask mergeManifestTask = project.getTasks().getTask(MergeManifestTask.class);
        if (mergeManifestTask != null) {
            commands.add(mergeManifestTask.getIntermediatePath(MergeManifestTask.MANIFEST_NAME));
        } else {
            commands.add(project.getChildFile("src/main/AndroidManifest.xml").getPath());
        }
        commands.add("--java");
        commands.add(getGeneratedDir().getPath());
        commands.add("--proguard");
        commands.add(getOutputPath(PROGUARD_RULE));
        commands.add("--no-version-vectors");
        commands.add("--min-sdk-version");
        commands.add(String.valueOf(project.defaultConfigModel.minSdkVersion));
        commands.add("--target-sdk-version");
        commands.add(String.valueOf(project.defaultConfigModel.targetSdkVersion));
        commands.add("--version-code");
        commands.add(String.valueOf(project.defaultConfigModel.versionCode));
        commands.add("--version-name");
        commands.add(project.defaultConfigModel.versionName);
        commands.add("--emit-ids");
        commands.add(getIntermediatePath("public.txt"));
        commands.add("--output-text-symbols");
        commands.add(getIntermediatePath("R.txt"));
        Set<String> assetsDirs = new ArraySet<>();
        scanProjectAssetsDirs(project, assetsDirs);
        for (String assetsDir : assetsDirs) {
            commands.add("-A");
            commands.add(assetsDir);
        }
        if (extraPkgNames.size() > 0) {
            StringBuilder builder = new StringBuilder();
            boolean notFirst = false;
            for (String extraPkgName : extraPkgNames) {
                if (notFirst) {
                    builder.append(':').append(extraPkgName);
                } else {
                    notFirst = true;
                    builder.append(extraPkgName);
                }
            }
            commands.add("--extra-packages");
            commands.add(builder.toString());
        }
        if (!project.isAppModule()) {
            commands.add("--non-final-ids");
        }
        if (variant.isDebug()) {
            commands.add("--debug-mode");
        }
        return commands;
    }
     */

    private void scanProjectAssetsDirs(AndroidProject project, Set<String> assetsDirs) {
        File assetsDir = project.getAssetsDir();
        if (assetsDir.exists()) {
            assetsDirs.add(assetsDir.getPath());
        }
        project.getDependencyHandler().accept(new DependencyVisitor() {
            @Override
            public void visitMavenDependency(MavenDependency dependency) {

            }

            @Override
            public void visitLibraryDependency(LibraryDependency dependency) {

            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                JavaProject dependsProject = dependency.getProject();
                scanProjectAssetsDirs((AndroidProject) dependsProject, assetsDirs);
                dependsProject.getDependencyHandler().accept(this);
            }
        });
    }

    private void scanProjectCompiledResources(Set<String> compiledResSet) {
        Task task = project.getTasks().getTask(CompileProjectResourcesTask.ID);
        String intermediatePath = task.getIntermediatePath();
        compiledResSet.addAll(getResFiles(new File(intermediatePath)));
        project.getDependencyHandler().accept(new DependencyVisitor() {
            @Override
            public void visitMavenDependency(MavenDependency dependency) {

            }

            @Override
            public void visitLibraryDependency(LibraryDependency dependency) {

            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                JavaProject dependsProject = dependency.getProject();
                Task projectTask = dependsProject.getTasks().getTask(CompileProjectResourcesTask.ID);
                String path = projectTask.getIntermediatePath();
                compiledResSet.addAll(getResFiles(new File(path)));
                dependsProject.getDependencyHandler().accept(this);
            }
        });
    }

    private void scanAarCompiledResources(Set<String> compiledResSet, Set<String> pkgNames) {
        Set<File> compiledDirs = new ArraySet<>();
        scanProjectAarCompiledDirs(project, compiledDirs, pkgNames);
        for (File compiledDir : compiledDirs) {
            Set<String> files = getResFiles(compiledDir);
            compiledResSet.addAll(files);
        }
    }

    private void scanProjectAarCompiledDirs(JavaProject project,
                                            Set<File> compiledDirs, Set<String> extraPkgNames) {
        project.getDependencyHandler().accept(new DependencyVisitor2() {

            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                if (libraryFiles == null) {
                    return;
                }
                for (LibraryFile libraryFile : libraryFiles) {
                    if (libraryFile.isAar()) {
                        File aarFile = libraryFile.getFile();
                        String compiledName = SecurityUtils.getPathAndTimeMD5(aarFile);
                        //添加已编译的文件夹
                        Task compileTask = project.getTasks().getTask(CompileAarResourcesTask.ID);
                        File compiledDir = new File(compileTask.getIntermediatePath(compiledName));
                        if (compiledDir.exists()) {
                            compiledDirs.add(compiledDir);
                        }
                        //添加aar AndroidManifest包名
                        String name = getPackage(libraryFile.getManifestFile());
                        if (name != null) {
                            extraPkgNames.add(name);
                        }
                    }
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                JavaProject dependencyProject = dependency.getProject();
                scanProjectAarCompiledDirs(dependencyProject, compiledDirs, extraPkgNames);
            }
        });
    }

    private Set<String> getResFiles(File file) {
        Set<String> set = new HashSet<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    set.addAll(getResFiles(child));
                }
            }
        } else {
            set.add(file.getPath());
        }
        return set;
    }

    private static String getPackage(File file) {
        try {
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (Pattern.compile("\\s*(package)\\s*(=)\\s*(\")([a-zA-Z0-9.]+)(\")").matcher(line).find()) {
                        break;
                    }
                }
                if (line != null) {
                    String name = line.substring(line.indexOf('"') + 1, line.lastIndexOf('"'));
                    return name;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
