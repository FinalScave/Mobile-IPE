package com.rapid.api.framework.project.toolchain;

import com.rapid.api.project.toolchain.Tool;
import com.rapid.framework.data.Key;
import com.rapid.framework.service.Service;
import com.rapid.util.function.BooleanConsumer;

/**
 * Created by Scave on 2024/12/9
 */
public interface ToolchainService extends Service {
    /**
     * 获取指定的工具链组件
     * @param key Key
     * @return 对应的工具链组件
     * @param <T> tool类型
     */
    <T extends Tool> T getTool(Key<T> key);

    /**
     * 设置指定的Toolchain
     * @param key Key
     * @param tool  对应的工具链组件
     * @param <T> tool类型
     */
    <T extends Tool> void setTool(Key<T> key, T tool);

    /**
     * 设置指定的Toolchain
     * @param identifier Tool的标识符
     * @param tool  对应的工具链组件
     */
    void replaceTool(String identifier, Tool tool);

    /**
     * 检查某个工具是否已经安装
     * @param tool 工具对象
     * @param willInstallAction 如果工具没有进行安装，即将进行安装时的行为
     */
    <T extends Tool> boolean checkToolAndInstall(T tool, Runnable willInstallAction);
}
