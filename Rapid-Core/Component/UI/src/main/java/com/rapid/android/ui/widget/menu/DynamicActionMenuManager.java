package com.rapid.android.ui.widget.menu;

import android.content.Context;
import android.util.ArrayMap;
import android.view.View;

import com.rapid.api.component.widget.menu.Menu;
import com.rapid.api.component.widget.menu.MenuItem;
import com.rapid.api.component.widget.menu.MenuItemBinder;
import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.extension.SafeCommand;
import com.rapid.framework.service.menu.MenuService;
import com.rapid.util.Pair;
import com.rapid.util.collection.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 动态菜单管理组件，适用于菜单项需要根据菜单enable动态显示/隐藏的情况
 *
 * @param <ItemArgType> 菜单项Action参数类型
 */
public final class DynamicActionMenuManager<ItemArgType> {
    private ArrayMap<String, Pair<PopupMenu, List<MenuItem>>> menuMap = new ArrayMap<>();
    private Context context;
    private View atView;
    private MenuItemBinder menuItemBinder;
    private MenuService<? extends MenuAction<ItemArgType>> menuProvider;

    public DynamicActionMenuManager(Context context, MenuService<? extends MenuAction<ItemArgType>> menuProvider) {
        this.context = context;
        this.menuProvider = menuProvider;
    }

    public DynamicActionMenuManager(View atView, MenuItemBinder menuItemBinder, MenuService<? extends MenuAction<ItemArgType>> menuProvider) {
        this.atView = atView;
        this.context = atView.getContext();
        this.menuItemBinder = menuItemBinder;
        this.menuProvider = menuProvider;
    }

    public void createPopupMenus() {
        List<? extends MenuAction<ItemArgType>> actions = menuProvider.getMenuActions();
        for (MenuAction<ItemArgType> action : actions) {
            String parentId = action.getParentId();
            if (parentId == null) {
                parentId = MenuAction.ID_ROOT;
            }
            checkMenuCreated(parentId);
        }
    }

    public void showMenu(ItemArgType arg) {
        clearItemsAndCheckShouldCreateNewMenu(arg);
        // 应用到MenuView上
        for (Map.Entry<String, Pair<PopupMenu, List<MenuItem>>> menuEntry : menuMap.entrySet()) {
            Pair<PopupMenu, List<MenuItem>> pair = menuEntry.getValue();
            PopupMenu popupMenu = pair.key;
            popupMenu.setMenuItems(pair.value);
            popupMenu.setOnMenuItemClickListener((Menu.OnMenuItemClickListener) item -> {
                String id = item.getId();
                Pair<PopupMenu, List<MenuItem>> subPair = menuMap.get(id);
                if (subPair != null) {
                    subPair.key.show();
                } else {
                    MenuAction<ItemArgType> action = menuProvider.getMenuAction(id);
                    SafeCommand.exec(action, obj -> obj.perform(arg));
                }
            });
        }
        // 显示根菜单
        Pair<PopupMenu, List<MenuItem>> rootPair = menuMap.get(MenuAction.ID_ROOT);
        if (!CollectionUtils.isEmpty(rootPair.value)) {
            rootPair.key.show();
        }
    }

    public void showMenuAt(View targetView, ItemArgType arg) {
        clearItemsAndCheckShouldCreateNewMenu(arg);
        // 应用到MenuView上
        for (Map.Entry<String, Pair<PopupMenu, List<MenuItem>>> menuEntry : menuMap.entrySet()) {
            Pair<PopupMenu, List<MenuItem>> pair = menuEntry.getValue();
            PopupMenu popupMenu = pair.key;
            popupMenu.atView(targetView);
            popupMenu.setMenuItems(pair.value);
            popupMenu.setOnMenuItemClickListener((Menu.OnMenuItemClickListener) item -> {
                String id = item.getId();
                Pair<PopupMenu, List<MenuItem>> subPair = menuMap.get(id);
                if (subPair != null) {
                    subPair.key.show();
                } else {
                    MenuAction<ItemArgType> action = menuProvider.getMenuAction(id);
                    SafeCommand.exec(action, obj -> obj.perform(arg));
                }
            });
        }
        // 显示根菜单
        Pair<PopupMenu, List<MenuItem>> rootPair = menuMap.get(MenuAction.ID_ROOT);
        if (!CollectionUtils.isEmpty(rootPair.value)) {
            rootPair.key.show();
        }
    }

    public void showMenuAt(View targetView, int x, int y, ItemArgType arg) {
        clearItemsAndCheckShouldCreateNewMenu(arg);
        // 应用到MenuView上
        for (Map.Entry<String, Pair<PopupMenu, List<MenuItem>>> menuEntry : menuMap.entrySet()) {
            Pair<PopupMenu, List<MenuItem>> pair = menuEntry.getValue();
            PopupMenu popupMenu = pair.key;
            popupMenu.setMenuItems(pair.value);
            popupMenu.setOnMenuItemClickListener((Menu.OnMenuItemClickListener) item -> {
                String id = item.getId();
                Pair<PopupMenu, List<MenuItem>> subPair = menuMap.get(id);
                if (subPair != null) {
                    subPair.key.showAtLocation(targetView, x, y);
                } else {
                    MenuAction<ItemArgType> action = menuProvider.getMenuAction(id);
                    SafeCommand.exec(action, obj -> obj.perform(arg));
                }
            });
        }
        // 显示根菜单
        Pair<PopupMenu, List<MenuItem>> rootPair = menuMap.get(MenuAction.ID_ROOT);
        if (!CollectionUtils.isEmpty(rootPair.value)) {
            rootPair.key.showAtLocation(targetView, x, y);
        }
    }

    private void clearItemsAndCheckShouldCreateNewMenu(ItemArgType arg) {
        // 先清除所有菜单项
        for (Map.Entry<String, Pair<PopupMenu, List<MenuItem>>> menuEntry : menuMap.entrySet()) {
            Pair<PopupMenu, List<MenuItem>> pair = menuEntry.getValue();
            pair.value.clear();
        }
        // 刷新MenuItem
        List<? extends MenuAction<ItemArgType>> actions = menuProvider.getMenuActions();
        for (MenuAction<ItemArgType> action : actions) {
            if (action.isEnabled(arg)) {
                String parentId = action.getParentId();
                if (parentId == null) {
                    parentId = MenuAction.ID_ROOT;
                }
                checkMenuCreated(parentId);
                Pair<PopupMenu, List<MenuItem>> pair = menuMap.get(parentId);
                List<MenuItem> items = pair.value;
                items.add(com.rapid.android.ui.widget.menu.MenuItem.fromAction(action));
            }
        }
    }

    private void checkMenuCreated(String parentId) {
        if (!menuMap.containsKey(parentId)) {
            PopupMenu popupMenu = new PopupMenu(context);
            if (atView != null) {
                popupMenu.atView(atView);
            }
            if (menuItemBinder != null) {
                popupMenu.setMenuItemLayout(menuItemBinder);
            }
            List<MenuItem> items = new ArrayList<>();
            menuMap.put(parentId, new Pair<>(popupMenu, items));
        }
    }
}
