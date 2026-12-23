package com.rapid.program.impl.js.rhino;

import com.rapid.toolchain.dalvik.dex.Dex;

import dalvik.system.PathClassLoader;

import java.io.File;
import java.io.IOException;

@SuppressWarnings("ResultOfMethodCallIgnored")
class FileAndroidClassLoader extends BaseAndroidClassLoader {
    private static int instanceCounter = 0;
    private final File dexFile;

    /**
     * Create a new instance with the given parent classloader
     *
     * @param parent the parent
     */
    public FileAndroidClassLoader(ClassLoader parent, File cacheDir) {
        super(parent);
        int id = instanceCounter++;
        dexFile = new File(cacheDir, id + ".dex");
        cacheDir.mkdirs();
        reset();
    }

    @Override
    protected Class<?> loadClass(Dex dex, String name) throws ClassNotFoundException {
        try {
            dex.writeTo(dexFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new PathClassLoader(dexFile.getPath(), getParent()).loadClass(name);
    }

    @Override
    protected Dex getLastDex() {
        if (dexFile.exists()) {
            try {
                return new Dex(dexFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    @Override
    protected void reset() {
        dexFile.delete();
    }
}
