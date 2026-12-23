package com.rapid.api.framework.domain.page;

import com.rapid.api.component.page.code.ProjectStructurePage;
import com.rapid.api.component.page.side.PageAnchor;
import com.rapid.api.component.page.side.ToolPage;
import com.rapid.api.component.page.side.ToolPageFactory;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;
import com.rapid.internal.assembly.domain.DomainPageServiceAssembler;

import java.util.List;

/**
 * 工程实操页面功能提供器
 */
@ExtendBy(ExtensionPoints.TOOL_PAGE_FACTORY)
@AssembleBy(DomainPageServiceAssembler.class)
public interface DomainPageService extends Service {
    /**
     * 注册功能页面创建器
     */
    void registerToolPageFactory(ToolPageFactory factory);

    /**
     * 获取工程结构页面
     */
    ProjectStructurePage getStructurePage();

    /**
     * 打开日志页面
     */
    void openPlatformLogPage();

    /**
     * 打开构建日志页面
     */
    void openBuildLogPage();

    /**
     * 打开文件页面
     */
    void openStructurePage();

    /**
     * 查找指定ID的工具页
     */
    ToolPage findToolPage(String pageId);

    /**
     * 查找指定类型的工具页
     */
    <T extends ToolPage> T findToolPage(Class<T> pageClass);

    /**
     * 打开指定ID的功能页面
     */
    void openToolPage(String pageId);

    /**
     * 关闭所有功能页
     */
    void closeAreas();

    /**
     * 关闭指定边的功能页
     */
    void closeArea(PageAnchor anchor);

    /**
     * 是否有任意的区域打开
     */
    boolean isAnyAreaOpen();

    /**
     * 判指定边的工具页是否已打开
     */
    boolean isAreaOpen(PageAnchor anchor);

    /**
     * 将已经注册的工具页创建出来
     */
    List<ToolPage> createToolPages(Project project, ProjectManager<?> projectManager);
}
