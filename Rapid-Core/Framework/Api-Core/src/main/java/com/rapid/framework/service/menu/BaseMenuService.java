package com.rapid.framework.service.menu;

import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.service.AbstractService;
import com.rapid.framework.action.menu.MenuAnchor;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.text.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class BaseMenuService<M extends MenuAction<?>> extends AbstractService implements MenuService<M> {
    protected final List<M> menuActions = new ArrayList<>();

    @Override
    public List<M> getMenuActions() {
        return menuActions;
    }

    @Override
    public M getMenuAction(String id) {
        for (M menuAction : menuActions) {
            if (menuAction.getId().equals(id)) {
                return menuAction;
            }
        }
        return null;
    }

    @Override
    public M getMenuActionByTitle(String title) {
        for (M menuAction : menuActions) {
            if (menuAction.getTitle().equals(title)) {
                return menuAction;
            }
        }
        return null;
    }

    @Override
    public synchronized void registerMenuAction(M action) {
        try {
            CollectionUtils.removeFirst(menuActions, m -> m.getId().equals(action.getId()));
            if (action.getAnchor() == MenuAnchor.FRONT) {
                menuActions.add(0, action);
            } else {
                menuActions.add(action);
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    @Override
    public synchronized void registerMenuActionAfter(M action, String targetId) {
        int targetIndex = CollectionUtils.findFirstIndex(menuActions, m -> {
            return StringUtils.isEqualIgnoreCase(m.getId(), targetId);
        });
        if (targetIndex == -1) {
            return;
        }
        menuActions.add(targetIndex + 1, action);
    }

    @Override
    public synchronized void registerMenuActionBefore(M action, String targetId) {
        int targetIndex = CollectionUtils.findFirstIndex(menuActions, m -> {
            return StringUtils.isEqualIgnoreCase(m.getId(), targetId);
        });
        if (targetIndex == -1) {
            return;
        }
        menuActions.add(targetIndex, action);
    }

    @Override
    public synchronized void removeMenuAction(String id) {
        CollectionUtils.removeFirst(menuActions, action -> action.getId().equals(id));
    }
}
