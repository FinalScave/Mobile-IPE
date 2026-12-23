package studio.java.base.lang.java.engine;

import androidx.collection.ArraySet;

import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.lang.engine.LanguageContext;
import com.rapid.api.lang.engine.baseModel.DocumentContentChange;
import com.rapid.api.lang.engine.baseModel.TextChange;
import com.rapid.api.project.Project;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import java.io.File;
import java.util.Collections;
import java.util.Set;

import studio.java.android.project.AndroidProject;
import studio.java.android.project.task.resources.LinkResourcesTask;
import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;
import studio.java.base.lang.java.compiler.CompileBatch;
import studio.java.base.lang.java.compiler.JavaCompilerService;
import studio.java.base.lang.java.compiler.file.JavaFileStore;
import studio.java.console.project.JavaConsoleProject;

public class JavaLanguageContext implements LanguageContext {
    private JavaCompilerService cacheCompiler;
    private boolean modifiedBuild = true;
    private volatile boolean isUsingCompiler;
    private JavaProject project;

    public JavaCompilerService compiler() {
        if (needsCompiler()) {
            cacheCompiler = createCompiler();
            modifiedBuild = false;
        }
        return cacheCompiler;
    }

    public boolean needsCompiler() {
        return modifiedBuild;
    }

    @Override
    public String getDynamicContent(VirtualFile virtualFile) {
        if (!(virtualFile instanceof LocalVirtualFile)) {
            return null;
        }
        return JavaFileStore.contents(((LocalVirtualFile) virtualFile).getPhysicalFile());
    }

    @Override
    public void dipOpenProject(Project project) {
        if (!(project instanceof JavaProject)) {
            return;
        }
        this.project = (JavaProject) project;
        JavaFileStore.setSourceRoots(getSourceRoots(this.project));
        String sdkPath;
        ToolchainService service = Platform.getService(ServiceKeys.TOOLCHAIN);
        if (project instanceof JavaConsoleProject) {
            sdkPath = service.getTool(Tool.JAVA_SDK).getJavaJarPath();
        } else {
            sdkPath = service.getTool(Tool.ANDROID_SDK).getAndroidJarPath();
            CompileBatch.useAndroid = true;
        }
        JavaFileStore.addClassNamesFromJar(sdkPath);
        for (File libraryFile : getLibraryFiles()) {
            JavaFileStore.addClassNamesFromJar(libraryFile);
        }
        modifiedBuild = true;
    }

    @Override
    public void didCloseProject(Project project) {

    }

    @Override
    public void didChangeDocumentContent(VirtualFile virtualFile, String newText) {
        JavaFileStore.change(new DocumentContentChange(virtualFile, null, newText));
        modifiedBuild = true;
    }

    @Override
    public void didChangeDocumentContent(VirtualFile virtualFile, TextChange textChange) {

    }

    @Override
    public void didSaveDocument(VirtualFile virtualFile) {

    }

    @Override
    public void didCloseDocument(VirtualFile virtualFile) {

    }

    @Override
    public void didCreateWorkspaceFile(VirtualFile virtualFile) {

    }

    @Override
    public void didDeleteWorkspaceFile(VirtualFile virtualFile) {

    }

    @Override
    public void didRenameWorkspaceFile(VirtualFile oldVirtualFile, VirtualFile newVirtualFile) {

    }

    private JavaCompilerService createCompiler() {
        Set<File> classPaths = getLibraryFiles();
        return new JavaCompilerService(classPaths, Collections.emptySet());
    }

    private Set<File> getLibraryFiles() {
        Set<File> classPaths = new ArraySet<>();
        project.accept(project -> {
            addProjectLibraries(classPaths, project);
        });
        return classPaths;
    }

    private void addProjectLibraries(Set<File> classPaths, JavaProject project) {
        project.getDependencyHandler().accept(new DependencyVisitor2() {
            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                if (libraryFiles == null) {
                    return;
                }
                for (LibraryFile libraryFile : libraryFiles) {
                    classPaths.add(libraryFile.getJarFile());
                }
            }
            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                dependency.getProject().getDependencyHandler().accept(this);
            }
        });
    }

    private Set<File> getSourceRoots(JavaProject rootProject) {
        Set<File> sourceRoots = new ArraySet<>();
        rootProject.accept(project -> {
            if (project instanceof AndroidProject) {
                Task task = project.getTasks().getTask(LinkResourcesTask.ID);
                if (task == null) {
                    return;
                }
                File generatedDir = task.getGeneratedDir();
                if (generatedDir != null && generatedDir.exists()) {
                    sourceRoots.add(generatedDir);
                }
            }
            File javaSourceDir = project.getJavaSourceDir();
            if (javaSourceDir.exists()) {
                sourceRoots.add(javaSourceDir);
            }
        });
        return sourceRoots;
    }
}
