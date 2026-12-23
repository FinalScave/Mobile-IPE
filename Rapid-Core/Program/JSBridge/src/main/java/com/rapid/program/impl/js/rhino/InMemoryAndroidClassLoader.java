package com.rapid.program.impl.js.rhino;

import android.os.Build;

import androidx.annotation.RequiresApi;

import com.rapid.toolchain.dalvik.dex.Dex;

import dalvik.system.InMemoryDexClassLoader;

import java.nio.ByteBuffer;

@RequiresApi(api = Build.VERSION_CODES.O)
class InMemoryAndroidClassLoader extends BaseAndroidClassLoader {
    private Dex last;

    public InMemoryAndroidClassLoader(ClassLoader parent) {
        super(parent);
    }

    @Override
    protected Class<?> loadClass(Dex dex, String name) throws ClassNotFoundException {
        last = dex;
        return new InMemoryDexClassLoader(ByteBuffer.wrap(dex.getBytes()), getParent()).loadClass(name);
    }

    @Override
    protected Dex getLastDex() {
        return last;
    }

    @Override
    protected void reset() {
        last = null;
    }
}
