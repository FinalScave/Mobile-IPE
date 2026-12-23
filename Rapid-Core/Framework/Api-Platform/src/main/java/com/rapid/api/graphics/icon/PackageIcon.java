package com.rapid.api.graphics.icon;

import android.graphics.drawable.Drawable;

import java.io.IOException;
import java.io.InputStream;

public class PackageIcon implements Icon {
    private final Drawable drawable;

    public PackageIcon(Object obj, String entryName) throws IOException {
        this(obj.getClass(), entryName);
    }

    public PackageIcon(Class<?> clazz, String entryName) throws IOException {
        this(clazz.getClassLoader(), entryName);
    }

    public PackageIcon(ClassLoader classLoader, String entryName) throws IOException {
        InputStream inputStream = classLoader.getResourceAsStream(entryName);
        this.drawable = Drawable.createFromStream(inputStream, entryName);
        inputStream.close();
    }

    @Override
    public Drawable getDrawable() {
        return drawable;
    }

    @Override
    public Drawable newDrawable() {
        return drawable.getConstantState().newDrawable();
    }
}
