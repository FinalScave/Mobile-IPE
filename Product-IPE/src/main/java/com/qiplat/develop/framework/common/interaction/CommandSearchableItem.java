package com.qiplat.develop.framework.common.interaction;

import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.command.Arguments;
import com.rapid.api.framework.common.command.CommandService;
import com.rapid.api.framework.common.interaction.BaseSearchableItem;
import com.rapid.api.graphics.icon.Icon;
import com.rapid.api.graphics.icon.ResIcon;
import com.qiplat.develop.R;

public class CommandSearchableItem extends BaseSearchableItem {
    private final String id;

    public CommandSearchableItem(String id) {
        this.id = id;
    }

    @Override
    public Icon getIcon() {
        return new ResIcon(R.drawable.ic_search_item_function);
    }

    @Override
    public void performClick(Context context) {
        CommandService commandService = Platform.getService(CommonServiceKeys.COMMAND);
        commandService.executeCommand(id, Arguments.NULL);
    }
}
