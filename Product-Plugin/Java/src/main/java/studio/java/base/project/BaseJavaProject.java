package studio.java.base.project;

import com.rapid.api.Platform;
import com.rapid.api.project.BaseProject;
import com.rapid.api.project.CodeProject;
import com.rapid.api.project.Project;
import com.rapid.framework.data.notification.Banner;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.task.Task;
import com.rapid.framework.data.notification.NotificationLevel;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import studio.java.api.PublicPathExt;
import studio.java.api.maven.MavenResolver;
import studio.java.api.project.JavaProject;
import studio.java.api.project.ProjectVisitor;
import studio.java.api.project.dependency.Dependency;
import studio.java.api.project.dependency.DependencyHandler;
import studio.java.api.project.file.FileCollection;
import studio.java.api.project.file.FileTree;
import studio.java.base.framework.maven.MavenResolverImpl;
import studio.java.base.project.dependency.BaseDependencyHandler;
import studio.java.base.project.file.SimpleFileCollection;
import studio.java.base.project.file.SimpleFileTree;
import studio.java.base.project.gradle.GradleProcessor;
import studio.java.base.project.gradle.SettingGradleProcessor;

public abstract class BaseJavaProject extends CodeProject implements JavaProject {
    protected MavenResolver mavenResolver;
    protected DependencyHandler dependencyHandler;
    protected JavaProject parent;
    protected List<JavaProject> subProjects;

    public BaseJavaProject() {
        String mavenPath = Platform.getSystemPath().getPublicPath(PublicPathExt.MAVEN);
        this.mavenResolver = new MavenResolverImpl(mavenPath);
        this.dependencyHandler = new BaseDependencyHandler();
    }

    @Override
    public File getBuildDir() {
        return getChildFile(Project.DIR_BUILD);
    }

    @Override
    public File getBuildGradleFile() {
        return getChildFile(BUILD_FILE_NAME);
    }

    @Override
    public File getSettingGradleFile() {
        return getChildFile(BUILD_SETTINGS_FILE_NAME);
    }

    @Override
    public File getJavaSourceDir() {
        return getChildFile(DIR_JAVA_SOURCE);
    }

    @Override
    public File getResourceDir() {
        return getChildFile(DIR_RESOURCE);
    }

    @Override
    public String getPath() {
        return projectDir.getPath();
    }

    @Override
    public String path(String name) {
        return getPath() + File.separator + name;
    }

    @Override
    public boolean isRootProject() {
        return parent == null;
    }

    @Override
    public JavaProject getRootProject() {
        JavaProject tmp = this;
        while (true) {
            if (tmp.isRootProject()) {
                return tmp;
            }
            tmp = tmp.getParent();
        }
    }

    @Override
    public void setParent(JavaProject project) {
        this.parent = project;
    }

    @Override
    public JavaProject getParent() {
        return parent;
    }

    @Override
    public void addSubProject(JavaProject project) {
        if (subProjects == null) {
            subProjects = new ArrayList<>();
        }
        subProjects.add(project);
    }

    @Override
    public List<JavaProject> getSubProjects() {
        return subProjects;
    }

    @Override
    public JavaProject findProject(String name) {
        if (subProjects == null) {
            return null;
        }
        for (JavaProject subProject : subProjects) {
            if (subProject.getName().equals(name)) {
                return subProject;
            }
        }
        return null;
    }

    @Override
    public JavaProject findProjectByPath(String path) {
        if (subProjects == null) {
            return null;
        }
        for (JavaProject subProject : subProjects) {
            if (subProject.getPath().equals(path)) {
                return subProject;
            }
        }
        return null;
    }

    @Override
    public FileCollection files(String... names) {
        return SimpleFileCollection.of(names);
    }

    @Override
    public FileTree fileTree(String path) {
        return SimpleFileTree.from(path(path));
    }

    @Override
    public DependencyHandler getDependencyHandler() {
        return dependencyHandler;
    }

    @Override
    public MavenResolver getMavenResolver() {
        return mavenResolver;
    }

    @Override
    public void accept(ProjectVisitor visitor) {
        visitor.visitProject(this);
        if (subProjects != null) {
            for (JavaProject subProject : subProjects) {
                subProject.accept(visitor);
            }
        }
    }

    @Override
    public void sync(ProjectManager.LoadingPresentation callback) throws Exception {
        reset();
        doModuleInitialize();
        List<Task> defaultTasks = getDefaultTasks();
        if (defaultTasks != null) {
            setTasks(defaultTasks);
        }
        File settingGradleFile = getSettingGradleFile();
        if (settingGradleFile.exists()) {
            studio.java.base.project.gradle.SettingGradleProcessor settingGradleProcessor = new SettingGradleProcessor(this);
            settingGradleProcessor.process(settingGradleFile);
        }
        if (subProjects != null) {
            for (JavaProject subProject : subProjects) {
                subProject.sync(callback);
            }
        }
        getBuildGradleProcessor().process(getBuildGradleFile());

        //获取远程依赖
        dependencyHandler.setMavenResolver(mavenResolver);

        dependencyHandler.resolveDependencies(new DependencyHandler.ResolveCallback() {
            @Override
            public void onResolve(Dependency dependency) {
                Banner params = new Banner(
                        "resolve", "Resolving " + dependency + "...", true);
                callback.showBanner(NotificationLevel.INFO, params);
            }

            @Override
            public void onSuccess() {
            }

            @Override
            public void onFailure(Dependency dependency, Throwable cause) {
                throw new RuntimeException("Resolve " + dependency + " error", cause);
            }
        });
        Banner params = new Banner(
                "initPorject", "Initializing Project '" + getName() + "'...", true);
        callback.showBanner(NotificationLevel.INFO, params);
        doModuleInitialize();
        if (isRootProject()) {
            doLastInitialize();
            callback.onSuccess();
        }
    }

    @Override
    public void reset() {
        if (subProjects != null) {
            for (JavaProject subProject : subProjects) {
                subProject.reset();
            }
            subProjects.clear();
            subProjects = null;
        }
        dependencyHandler.reset();
        mavenResolver.reset();
    }

    public abstract GradleProcessor getBuildGradleProcessor();

    public abstract void doModuleInitialize();

    public abstract void doLastInitialize();

    @Override
    public void recycle() {
        super.recycle();
        if (subProjects != null) {
            for (JavaProject subProject : subProjects) {
                subProject.recycle();
            }
            subProjects.clear();
        }
    }
}
