package com.rapid.framework;

import com.rapid.framework.data.Key;

/**
 * 框架管理器
 */
public interface FrameworkManager extends Disposable {

    <F extends Framework> F getFramework(Key<F> key);

    <F extends Framework, M extends MultiFramework<F>> F getFramework(Key<M> key, String identifier);
    <F extends Framework> void registerFramework(Key<F> key, F framework);
}
