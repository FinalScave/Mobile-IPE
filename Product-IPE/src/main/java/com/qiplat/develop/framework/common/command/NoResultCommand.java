package com.qiplat.develop.framework.common.command;

import com.rapid.api.framework.common.command.Arguments;
import com.rapid.api.framework.common.command.Command;

public abstract class NoResultCommand implements Command {
    private final String group;

    public NoResultCommand(String group) {
        this.group = group;
    }

    @Override
    public String getGroup() {
        return group;
    }

    @Override
    public Object execute(Arguments args) {
        run(args);
        return null;
    }

    public abstract void run(Arguments args);
}
