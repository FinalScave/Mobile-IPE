package com.rapid.api.framework.project;

import android.net.Uri;

import com.rapid.api.framework.project.primary.ProjectImportingCallback;
import com.rapid.api.framework.project.primary.ProjectCreationOption;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.api.project.preview.MigrateException;
import com.rapid.api.project.preview.ProjectPreview;
import com.rapid.framework.MultiFramework;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.annotation.PathSuffix;
import com.rapid.framework.annotation.Experimental;
import com.rapid.internal.assembly.project.ProjectFrameworkAssembler;
import com.rapid.framework.service.Service;
import com.rapid.util.function.Consumer;

import java.io.File;
import java.util.List;

/**
 * 项目管理框架
 *
 * @author Scave
 */
@AssembleBy(ProjectFrameworkAssembler.class)
public interface ProjectFramework extends MultiFramework<ProjectManager<?>> {
    /**
     * 获取项目管理器集
     *
     * @return 项目管理器集
     */
    List<ProjectManager<?>> getManagers();

    /**
     * 遍历项目管理器
     */
    void forEachManager(Consumer<ProjectManager<?>> consumer);

    /**
     * 使用指定项目管理器的指定Service
     * @param identifier 项目管理器标识符
     * @param klass Service类型
     * @param consumer 回调接口
     */
    <T extends Service> void withService(String identifier, Class<T> klass, Consumer<T> consumer);

    /**
     * 判断是否有对应的项目管理器
     *
     * @param identifier 工程类型
     * @return 项目管理器
     */
    boolean hasManager(String identifier);

    /**
     * 判断是否有已注册的项目管理器
     */
    boolean hasAnyManager();

    /**
     * 注册项目管理亲
     *
     * @param manager 项目管理器
     */
    void registerManager(ProjectManager<?> manager);

    /**
     * 移除指定项目管理亲
     *
     * @param typeId 项目类型ID
     */
    void removeManager(String typeId);

    /**
     * 获取指定项目的项目管理亲
     *
     * @param typeId 项目类型ID
     */
    ProjectManager<?> getManager(String typeId);

    /**
     * 获取项目对应的项目管理器
     */
    ProjectManager<?> getManager(Project project);

    /**
     * 获取当前项目管理亲
     */
    ProjectManager<?> getActiveManager();

    /**
     * 识别指定文件夹是否为可标识的工程
     *
     * @return 如果是则返回对应项目管理器
     */
    ProjectManager<?> identifyProject(File dir);

    /**
     * 获取当前活跃的的项目
     */
    Project getActiveProject();

    /**
     * 是否在加载中
     */
    boolean isLoading(Project project);

    /**
     * 关闭指定工程
     * @param project 欲关闭的工程
     */
    void closeProject(Project project);

    /**
     * 导入工程
     *
     * @param path 工程路径
     */
    void importProject(@PathSuffix(FileSuffixes.SOURCE_ZIP) String path, ProjectImportingCallback callback);

    /**
     * 导入工程
     *
     * @param uri 工程的Uri，此处需要注意的是，即便是私有目录的Uri，只要是从外部打开结绳，都拥有短暂的权限去读取
     */
    @Experimental
    void importProject(Uri uri, ProjectImportingCallback callback);

    /**
     * 迁移工程到当前平台
     * @param sourceDir 工程源路径
     * @param destDir 欲迁移到的目标文件夹
     * @return 返回迁移后读取出来的 ProjectPreview 对象
     * @throws MigrateException 如果迁移失败，则抛出迁移失败异常
     */
    ProjectPreview migrateProject(File sourceDir, File destDir) throws MigrateException;

    /**
     * 重新扫描工程
     */
    void scanProjectPreviews();

    /**
     * 获取所有工程
     */
    List<ProjectPreview> getProjectPreviews();

    /**
     * 添加一个工程到列表
     */
    void addProjectPreview(ProjectPreview projectPreview);

    /**
     * 获取创建工程的方式选项
     */
    List<ProjectCreationOption> getProjectCreationOptions();

    /**
     * 增加创建工程方式
     *
     * @param creationOption 项目创建方式
     */
    void addProjectCreationOption(ProjectCreationOption creationOption);
}
