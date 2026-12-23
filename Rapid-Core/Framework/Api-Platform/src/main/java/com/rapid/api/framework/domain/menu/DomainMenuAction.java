package com.rapid.api.framework.domain.menu;

import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.data.DataHolder;

public interface DomainMenuAction extends MenuAction<DataHolder> {
    String ID_NAVIGATION = "ID_NAVIGATION";
    String ID_SAVE = "ID_SAVE";
    String ID_PLATFORM_LOG = "ID_PLATFORM_LOG";
    String ID_BUILD_LOG = "ID_BUILD_LOG";
    String ID_EDIT = "ID_EDIT";
    String ID_PROJECT = "ID_PROJECT";
    String ID_TOOL = "ID_TOOL";

    String ID_PROJECT_BACKUP = "ID_PROJECT_BACKUP";
    String ID_PROJECT_SHARE = "ID_PROJECT_SHARE";

    String ID_TOOL_CHOOSE_COLOR = "ID_TOOL_CHOOSE_COLOR";
    String ID_TOOL_CHOOSE_PATH = "ID_TOOL_CHOOSE_PATH";

    @Override
    default String getParentId() {
        return ID_ROOT;
    }
}
