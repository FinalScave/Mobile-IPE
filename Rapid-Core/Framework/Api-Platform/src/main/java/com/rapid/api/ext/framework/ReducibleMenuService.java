package com.rapid.api.ext.framework;

import com.rapid.framework.action.menu.MenuAction;
import com.rapid.framework.extension.Reducible;
import com.rapid.framework.service.menu.BaseMenuService;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.function.Predicate;

public class ReducibleMenuService<M extends MenuAction<?>> extends BaseMenuService<M> implements Reducible {
    @Override
    public void reduceBy(ClassLoader classLoader) {
        CollectionUtils.removeAll(menuActions, m -> m.getClass().getClassLoader() == classLoader);
    }
}
