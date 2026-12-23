package com.rapid.api.component.page.side;

import com.rapid.framework.action.menu.DefaultMenuRegistry;
import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.data.DataHolder;

public class ToolPageMenuRegistry extends DefaultMenuRegistry<DataHolder> {
    private ShowAsActionKind showAsActionKind = ShowAsActionKind.IF_ROOM;

    @SafeVarargs
    public static ToolPageMenuRegistry fromActions(MenuAction<DataHolder>... menuActions) {
        ToolPageMenuRegistry registry = new ToolPageMenuRegistry();
        for (MenuAction<DataHolder> menuAction : menuActions) {
            registry.add(menuAction);
        }
        return registry;
    }

    public ShowAsActionKind getShowAsActionKind() {
        return showAsActionKind;
    }

    public void setShowAsActionKind(ShowAsActionKind showAsActionKind) {
        this.showAsActionKind = showAsActionKind;
    }

    public enum ShowAsActionKind {
        IF_ROOM,
        NEVER
    }
}
