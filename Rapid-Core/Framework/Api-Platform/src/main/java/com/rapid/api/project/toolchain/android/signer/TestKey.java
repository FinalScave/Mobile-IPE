package com.rapid.api.project.toolchain.android.signer;

import com.rapid.api.project.toolchain.Installable;

/**
 * 测试用的Key
 */
public abstract class TestKey implements Installable {

    public abstract KeyStoreParams toStoreParams();
}
