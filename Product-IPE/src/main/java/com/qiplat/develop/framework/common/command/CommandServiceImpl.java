package com.qiplat.develop.framework.common.command;

import androidx.collection.ArrayMap;

import com.qiplat.develop.AppConfig;
import com.qiplat.develop.framework.common.command.app.AiFaDianDonateCommand;
import com.qiplat.develop.framework.common.command.app.TiecodeDocumentHelpCommand;
import com.rapid.api.ext.framework.ReducibleListRegistry;
import com.rapid.api.framework.common.command.Arguments;
import com.rapid.api.framework.common.command.ArgumentsAdapter;
import com.rapid.api.framework.common.command.Command;
import com.rapid.api.framework.common.command.CommandService;
import com.rapid.boot.annotation.CommandRegistryOwner;
import com.rapid.framework.BackgroundTask;
import com.rapid.util.android.LocaleUtils;
import com.rapid.util.function.Consumer;
import com.rapid.util.reflect.Reflect;
import com.rapid.util.text.StringUtils;

import java.util.Map;

@CommandRegistryOwner(
        entryClass = CommandServiceImpl.REGISTRY_ENTRY_CLASS,
        entryMethod = CommandServiceImpl.REGISTRY_ENTRY_METHOD
)
public class CommandServiceImpl extends ReducibleListRegistry<Command> implements CommandService {
    protected final static String REGISTRY_ENTRY_CLASS = "com.qiplat.develop.framework.common.command.MethodCommandsRegistry";
    protected final static String REGISTRY_ENTRY_METHOD = "register";
    private Map<Class<?>, ArgumentsAdapter<?>> adapterMap = new ArrayMap<>();

    public CommandServiceImpl() {
        // 注册一些内置的Command
        if (LocaleUtils.isChinese()) {
            add(new AiFaDianDonateCommand());
        }
        if (AppConfig.isTiecode()) {
            add(new TiecodeDocumentHelpCommand());
        }
        Reflect.on(REGISTRY_ENTRY_CLASS).call(REGISTRY_ENTRY_METHOD, this);
    }

    @Override
    public Object executeCommand(String id, Arguments args) {
        for (Command command : list) {
            if (StringUtils.isEqualIgnoreCase(command.getId(), id)) {
                return command.execute(args == null ? Arguments.NULL : args);
            }
        }
        return null;
    }

    @Override
    public void executeCommand(String id, Arguments args, Consumer<Object> result) {
        BackgroundTask.getInstance().execute(() -> {
            Object obj = executeCommand(id, args);
            result.accept(obj);
        });
    }

    @Override
    public <T> void addArgumentsAdapter(Class<T> type, ArgumentsAdapter<T> adapter) {
        adapterMap.put(type, adapter);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> ArgumentsAdapter<T> getArgumentsAdapter(Class<T> type) {
        return (ArgumentsAdapter<T>) adapterMap.get(type);
    }
}
