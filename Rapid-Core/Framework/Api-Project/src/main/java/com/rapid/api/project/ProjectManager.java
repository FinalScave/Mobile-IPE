package com.rapid.api.project;

import com.rapid.api.project.menu.ProjectMenuRegistry;
import com.rapid.framework.EventFramework;
import com.rapid.framework.annotation.Experimental;
import com.rapid.framework.data.notification.Banner;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.framework.service.ServiceIntegrator;

import java.io.File;
import java.util.List;

/**
 * 项目管理器接口
 *
 * @param <T> Project实现类型
 * @author Scave
 */
public interface ProjectManager<T extends Project> extends EventFramework, ServiceIntegrator {
    String SOURCE_ZIP_SUFFIX = ".rsz";

    /**
     * 获取工程类型标识符
     */
    @Override
    String getIdentifier();

    /**
     * 获取项目类型描述信息
     * @return 项目类型信息
     */
    TypeDescription getTypeDescription();

    /**
     * 获取工程模板
     *
     * @return 工程模板
     */
    List<Template<T>> getTemplates();

    /**
     * 获取指定索引的项目模板
     *
     * @param index 索引
     */
    Template<T> getTemplate(int index);

    /**
     * 增加工程模板
     */
    void addTemplate(Template<T> template);

    /**
     * 删除工程模板
     */
    void removeTemplate(String name);

    /**
     * 获取模板数量
     *
     * @return 模板数量
     */
    int getTemplateCount();

    /**
     * 获取文件管理器
     */
    ProjectFileManager<T> getFileManager();

    /**
     * 获取自定义的项目操作菜单
     *
     * @return 自定义项目菜单集合
     */
    @Experimental
    ProjectMenuRegistry getMenuRegistry();

    /**
     * 创建工程对象
     */
    T newProject();

    /**
     * 加载工程
     * 该方法会在openProject之后调用
     */
    void load(T project, LoadingPresentation presentation);

    /**
     * 判断某个文件夹是否为当前类型工程文件夹
     * 该方法用于识别没有project.json的项目
     */
    boolean isProjectDir(File dir);

    /**
     * 备份
     *
     * @return 返回备份路径
     */
    String backup(T project);

    /**
     * 删除项目
     *
     * @param project 项目
     */
    void delete(T project);

    /**
     * 加载工程回调接口
     */
    interface LoadingPresentation {
        void showBanner(NotificationLevel level, Banner banner);

        void onSuccess();

        void onFailure(Throwable e);
    }
}
