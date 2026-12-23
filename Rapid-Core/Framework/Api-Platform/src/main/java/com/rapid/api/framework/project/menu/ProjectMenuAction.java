package com.rapid.api.framework.project.menu;

import com.rapid.api.project.Project;
import com.rapid.framework.action.menu.MenuAction;

public interface ProjectMenuAction extends MenuAction<Project> {
    String ID_BACKUP = "ID_BACKUP";
    String ID_DELETE = "ID_DELETE";
    String ID_SHARE = "ID_SHARE";
    String ID_RENAME = "ID_RENAME";

    @Override
    default String getParentId() {
        return null;
    }
}
