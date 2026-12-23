package com.rapid.api.framework.common.command;

import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.data.registry.ListRegistry;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;
import com.rapid.util.function.Consumer;

/**
 * 命令模式功能提供器
 */
@ExtendBy(ExtensionPoints.COMMAND)
public interface CommandService extends Service, ListRegistry<Command> {
    /**
     * 执行指定的Command
     *
     * @param id   Command的唯一标识ID
     * @param args 命令参数
     * @return 命令执行结果
     */
    Object executeCommand(String id, Arguments args);

    /**
     * 异步执行指定的Command
     *
     * @param id   Command的唯一标识ID
     * @param args 命令参数
     * @param result 结果接收
     */
    void executeCommand(String id, Arguments args, Consumer<Object> result);

    /**
     * 注册一个参数适配器，用于将各种类型的参数适配到 {@link Arguments} 类型
     * @param type 参数类型
     * @param adapter 适配器实例
     * @param <T> 参数类型泛型
     */
    <T> void addArgumentsAdapter(Class<T> type, ArgumentsAdapter<T> adapter);

    /**
     * 获取指定参数类型的参数适配器，用于将该类型的参数适配到 {@link Arguments} 类型
     * @param type 参数类型
     * @param <T> 参数类型泛型
     */
    <T> ArgumentsAdapter<T> getArgumentsAdapter(Class<T> type);
}
