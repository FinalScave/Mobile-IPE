package com.rapid.program.impl.js.rhino;

import com.rapid.toolchain.dalvik.dex.Dex;
import com.rapid.toolchain.dalvik.dx.cf.direct.DirectClassFile;
import com.rapid.toolchain.dalvik.dx.cf.direct.StdAttributeFactory;
import com.rapid.toolchain.dalvik.dx.command.dexer.DxContext;
import com.rapid.toolchain.dalvik.dx.dex.DexOptions;
import com.rapid.toolchain.dalvik.dx.dex.cf.CfOptions;
import com.rapid.toolchain.dalvik.dx.dex.cf.CfTranslator;
import com.rapid.toolchain.dalvik.dx.dex.file.DexFile;
import com.rapid.toolchain.dalvik.dx.merge.CollisionPolicy;
import com.rapid.toolchain.dalvik.dx.merge.DexMerger;

import org.mozilla.javascript.GeneratedClassLoader;

import java.io.IOException;


/**
 * Use dx to compile java bytecode to dex bytecode
 */
public abstract class BaseAndroidClassLoader extends ClassLoader implements GeneratedClassLoader {

    /**
     * Create a new instance with the given parent classloader
     *
     * @param parent the parent
     */
    public BaseAndroidClassLoader(ClassLoader parent) {
        super(parent);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<?> defineClass(String name, byte[] data) {
        try {
            DexOptions dexOptions = new DexOptions();
            DexFile dexFile = new DexFile(dexOptions);
            DirectClassFile classFile = new DirectClassFile(data, name.replace('.', '/') + ".class", true);
            classFile.setAttributeFactory(StdAttributeFactory.THE_ONE);
            classFile.getMagic();
            DxContext context = new DxContext();
            dexFile.add(CfTranslator.translate(context, classFile, null, new CfOptions(), dexOptions, dexFile));
            Dex dex = new Dex(dexFile.toDex(null, false));
            Dex oldDex = getLastDex();
            if (oldDex != null) {
                dex = new DexMerger(new Dex[]{dex, oldDex}, CollisionPolicy.KEEP_FIRST, context).merge();
            }
            return loadClass(dex, name);
        } catch (IOException | ClassNotFoundException e) {
            throw new FatalLoadingException(e);
        }
    }

    protected abstract Class<?> loadClass(Dex dex, String name) throws ClassNotFoundException;

    protected abstract Dex getLastDex();

    protected abstract void reset();

    /**
     * Does nothing
     *
     * @param aClass ignored
     */
    @Override
    public void linkClass(Class<?> aClass) {
        //doesn't make sense on android
    }

    /**
     * Try to load a class. This will search all defined classes, all loaded jars and the parent class loader.
     *
     * @param name    the name of the class to load
     * @param resolve ignored
     * @return the class
     * @throws ClassNotFoundException if the class could not be found in any of the locations
     */
    @Override
    public Class<?> loadClass(String name, boolean resolve)
            throws ClassNotFoundException {
        Class<?> loadedClass = findLoadedClass(name);
        if (loadedClass == null) {
            Dex dex = getLastDex();
            if (dex != null) {
                loadedClass = loadClass(dex, name);
            }
            if (loadedClass == null) {
                loadedClass = getParent().loadClass(name);
            }
        }
        return loadedClass;
    }

    /**
     * Might be thrown in any Rhino method that loads bytecode if the loading failed
     */
    public static class FatalLoadingException extends RuntimeException {
        FatalLoadingException(Throwable t) {
            super("Failed to define class", t);
        }
    }
}
