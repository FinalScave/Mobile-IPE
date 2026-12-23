package com.rapid.api.project.menu;

import com.rapid.api.project.Project;
import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.registry.DefaultListRegistry;
import com.rapid.framework.extension.Reducible;
import com.rapid.util.text.StringUtils;

public class DefaultProjectMenuRegistry extends DefaultListRegistry<MenuAction<Project>>
        implements ProjectMenuRegistry, Reducible {

    @Override
    public MenuAction<Project> getMenuAction(String id) {
        return findIf(action -> StringUtils.isEqualIgnoreCase(id, action.getId()));
    }

    @Override
    public void reduceBy(ClassLoader classLoader) {
        removeIf(action -> action.getClass().getClassLoader() == classLoader);
    }
}
