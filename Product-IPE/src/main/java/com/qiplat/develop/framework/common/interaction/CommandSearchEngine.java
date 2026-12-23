package com.qiplat.develop.framework.common.interaction;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.command.Command;
import com.rapid.api.framework.common.command.CommandService;
import com.rapid.api.framework.common.interaction.SearchEngine;
import com.rapid.util.text.StringUtils;
import com.rapid.framework.data.descriptor.HighlightText;
import com.rapid.framework.data.descriptor.IntRange;

import java.util.List;

public class CommandSearchEngine implements SearchEngine {
    @Override
    public void search(String content, SearchPresentation presentation) {
        content = content.toLowerCase();
        CommandService commandService = Platform.getService(CommonServiceKeys.COMMAND);
        List<Command> commands = commandService.getAll();
        for (Command command : commands) {
            String displayName = command.getDisplayName();
            String group = command.getGroup();
            if (group.contains(Command.GROUP_EDITOR) || group.contains(Command.GROUP_PROJECT)) {
                continue;
            }
            String lowerName = displayName.toLowerCase();
            String lowerGroup = group.toLowerCase();
            int contentIndexInName = lowerName.indexOf(content);
            int contentIndexInGroup = lowerGroup.indexOf(content);
            if (contentIndexInName >= 0 || contentIndexInGroup >= 0) {
                CommandSearchableItem item = new CommandSearchableItem(command.getId());
                IntRange[] titleRanges = null;
                IntRange[] descRanges = null;
                if (contentIndexInName >= 0) {
                    titleRanges = new IntRange[] {
                            IntRange.forLength(contentIndexInName, content.length())
                    };
                }
                if (contentIndexInGroup >= 0) {
                    descRanges = new IntRange[] {
                            IntRange.forLength(contentIndexInGroup, content.length())
                    };
                }
                HighlightText title = new HighlightText(displayName, titleRanges);
                String desc;
                if (StringUtils.isEmpty(group)) {
                    desc = displayName;
                } else {
                    desc = group + ": " + displayName;
                }
                HighlightText description = new HighlightText(desc, descRanges);
                item.setTitle(title);
                item.setDescription(description);
                presentation.addItem(item);
            }
        }
    }
}
