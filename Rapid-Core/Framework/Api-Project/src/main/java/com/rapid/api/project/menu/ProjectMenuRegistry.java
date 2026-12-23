package com.rapid.api.project.menu;

import com.rapid.api.project.Project;
import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.data.registry.ListRegistry;

public interface ProjectMenuRegistry extends ListRegistry<MenuAction<Project>> {
    MenuAction<Project> getMenuAction(String id);
}
