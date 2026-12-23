package studio.java.api.project;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.task.Task;
import com.rapid.framework.data.Resettable;
import studio.java.api.maven.MavenResolver;
import studio.java.api.project.dependency.DependencyHandler;
import studio.java.api.project.file.FileCollection;
import studio.java.api.project.file.FileTree;

import java.io.File;
import java.util.List;

/**
 * Java工程基础接口
 * @author Scave
 */
public interface JavaProject extends Resettable, Project {
    String BUILD_FILE_NAME = "build.gradle";
    String BUILD_SETTINGS_FILE_NAME = "settings.gradle";
    String DIR_JAVA_SOURCE = "src/main/java";
    String DIR_RESOURCE = "src/main/resources";

    File getBuildDir();

    File getBuildGradleFile();

    File getSettingGradleFile();

    String getPath();

    String path(String name);

    File getJavaSourceDir();

    File getResourceDir();

    /**
     * 是否为根工程
     */
    boolean isRootProject();

    /**
     * 获取根工程
     */
    JavaProject getRootProject();

    void setParent(JavaProject project);

    /**
     * 获取父工程
     */
    JavaProject getParent();

    void addSubProject(JavaProject project);

    /**
     * 获取子工程对象
     */
    List<JavaProject> getSubProjects();

    /**
     * 查找指定项目
     * @param name 项目名称
     */
    JavaProject findProject(String name);

    /**
     * 查找指定项目
     * @param path 项目路径
     */
    JavaProject findProjectByPath(String path);

    /**
     * 获取文件集合
     * @param names 相对路径
     */
    FileCollection files(String... names);

    /**
     * 获取文件树
     * @param name 相对路径
     */
    FileTree fileTree(String name);

    /**
     * 获取依赖管理器
     */
    DependencyHandler getDependencyHandler();
    /**
     * 获取MavenResolver
     */
    MavenResolver getMavenResolver();

    /**
     * 获取默认的Tasks
     */
    List<Task> getDefaultTasks();

    /**
     * 同步
     */
    void sync(ProjectManager.LoadingPresentation callback) throws Exception;

    /**
     * 接受Visitor访问
     * @param visitor 访问器
     */
    void accept(ProjectVisitor visitor);
}