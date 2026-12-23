package com.rapid.api.framework.project;

import com.rapid.api.framework.project.component.ComponentManager;
import com.rapid.api.framework.project.file.FileMenuService;
import com.rapid.api.framework.project.file.ProjectFileExtender;
import com.rapid.api.framework.project.file.ProjectStructureService;
import com.rapid.api.framework.project.spelling.SpellingCheckerService;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.framework.data.Key;

/**
 * 项目相关功能提供器的键名定义
 * @author Scave
 */
public interface ProjectServiceKeys {
    /**
     * 编程语言
     */
    Key<LanguageManager> LANGUAGE = new Key<>(LanguageManager.class);

    /**
     * 项目结构管理功能
     */
    Key<ProjectStructureService> STRUCTURE = new Key<>(ProjectStructureService.class);

    /**
     * 项目文件类型功能
     */
    Key<ProjectFileExtender> FILE_EXTENSION = new Key<>(ProjectFileExtender.class);

    /**
     * 项目文件菜单功能
     */
    Key<FileMenuService> FILE_MENU = new Key<>(FileMenuService.class);
    /**
     * 拼写检查功能
     */
    Key<SpellingCheckerService> SPELLING_CHECKER = new Key<>(SpellingCheckerService.class);
    /**
     * 组件管理器
     */
    Key<ComponentManager> COMPONENT = new Key<>(ComponentManager.class);
    /**
     * 工具链服务
     */
    Key<ToolchainService> TOOLCHAIN = new Key<>(ToolchainService.class);
}
