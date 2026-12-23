package com.rapid.program.impl.manager;

import com.rapid.api.Platform;
import com.rapid.framework.ContextFramework;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.extension.Reducible;

final class ReduceManager implements Reducible {
    public final static ReduceManager INSTANCE = new ReduceManager();

    private ReduceManager() {
    }

    @Override
    public void reduceBy(ClassLoader classLoader) {
        // 移除 DataHolder 内保存的数据
        ContextFramework framework = Platform.getFramework();
        DataHolder dataHolder = framework.getDataHolder();
        dataHolder.removeIf((arg1, arg2) -> {
            if (arg2 == null) {
                return false;
            }
            return arg2.getClass().getClassLoader() == classLoader;
        });
        // 移除 Action
        framework.removeActionIf(action -> action.getClass().getClassLoader() == classLoader);
        // 移除 Event
        framework.removeEventIf(event -> event.getClass().getClassLoader() == classLoader);
        // 遍历Service,自顶向下进行 reduce
        framework.forEachService(service -> {
            if (service instanceof Reducible) {
                ((Reducible) service).reduceBy(classLoader);
            }
        });
    }
}
