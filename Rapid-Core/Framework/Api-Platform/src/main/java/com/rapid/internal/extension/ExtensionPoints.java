package com.rapid.internal.extension;

/**
 * 扩展点定义
 */
public interface ExtensionPoints {
    //==================================================== 平台相关
    String SERVICE = "platform.service";
    String DATA_BEAN = "platform.dataBean";
    String COMMAND = "platform.command";
    String SWEET_AGENT = "platform.sweetAgent";
    String SEARCH_ENGINE = "platform.searchEngine";
    String INTENT_LAUNCH_HANDLER = "platform.intentLaunchHandler";
    String SETTINGS_BUILDER = "platform.settingsBuilder";
    String APP_THEME = "platform.theme.app";
    String EDITOR_THEME = "platform.theme.editor";
    String EDITOR_COLOR_CONFIG = "platform.editor.colorConfig";

    String ICON = "platform.icon";
    String LOG_RECEIVER_EVENT = "platform.event.logReceiver";
    String SYSTEM_RECEIVER_EVENT = "platform.event.systemReceiver";
    String JSON_PERSISTENCE_FUNCTION = "platform.jsonPersistenceFunction";
    String PERSISTENCE_ENGINE = "platform.persistenceEngine";
    String HYPERLINK_INTERCEPTOR = "platform.hyperLinkInterceptor";

    //==================================================== 领域工程编辑
    String DOMAIN_MENU = "domain.menu";
    String DOMAIN_MENU_EDIT = "domain.menu.edit";
    String DOMAIN_MENU_TAB = "domain.menu.windowTab";
    String EDITOR_MENU_CODE = "domain.menu.editor.code";
    String EDITOR_MENU_TEXT = "domain.menu.editor.text";
    String WINDOW_EVENT = "domain.event.window";
    String TOOL_PAGE_FACTORY = "domain.toolPageFactory";
    String WINDOW_FACTORY = "domain.windowFactory";

    //==================================================== 工程相关
    String PROJECT_CREATE_OPTION = "project.creationOption";
    String FILE_MENU = "project.menu.file";
    String FILE_OPEN_WITH_EDITOR = "project.file.openWithEditor";
    String PROJECT_FILE_EVENT = "project.event.file";
    String PROJECT_FILE_UI_EVENT = "project.event.fileUi";
    String PROJECT_LIFECYCLE_EVENT = "project.event.lifecycle";
    String PROJECT_MANAGER = "project.manager";
    String PROJECT_TEMPLATE = "project.template";
    String PROJECT_FILE_CREATE_OPTION = "project.file.creationOption";
    String PROJECT_FILE_EXPAND_OPTION = "project.file.expansionCase";
    String PROJECT_FILE_OPEN_OPTION = "project.file.openingOption";
    String COMPONENT = "project.component";
    String LANGUAGE_FACTORY = "project.language";
    String LANGUAGE_ENGINE = "project.language.engine";
    String LANGUAGE_OPERATOR = "project.language.operatorProvider";
    String TOOLCHAIN = "project.toolchain";
}
