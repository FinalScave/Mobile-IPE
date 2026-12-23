package com.rapid.api.ext.plugin;

import android.content.res.AssetFileDescriptor;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.content.res.loader.ResourcesLoader;
import android.graphics.Movie;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.io.InputStream;

final class CombinedResources extends Resources {
    private final Resources mainResources;
    private final Resources extraResources;

    public CombinedResources(Resources mainResources, Resources extraResources) {
        super(mainResources.getAssets(), mainResources.getDisplayMetrics(), mainResources.getConfiguration());
        this.mainResources = mainResources;
        this.extraResources = extraResources;
    }

    @NonNull
    @Override
    public CharSequence getText(int id) throws NotFoundException {
        try {
            return mainResources.getText(id);
        } catch (NotFoundException e1) {
            return extraResources.getText(id);
        }
    }

    @NonNull
    @Override
    public Typeface getFont(int id) throws NotFoundException {
        try {
            return mainResources.getFont(id);
        } catch (NotFoundException e1) {
            return extraResources.getFont(id);
        }
    }

    @NonNull
    @Override
    public CharSequence getQuantityText(int id, int quantity) throws NotFoundException {
        try {
            return mainResources.getQuantityText(id, quantity);
        } catch (NotFoundException e1) {
            return extraResources.getQuantityText(id, quantity);
        }
    }

    @NonNull
    @Override
    public String getString(int id) throws NotFoundException {
        try {
            return mainResources.getString(id);
        } catch (NotFoundException e1) {
            return extraResources.getString(id);
        }
    }

    @NonNull
    @Override
    public String getString(int id, Object... formatArgs) throws NotFoundException {
        try {
            return mainResources.getString(id, formatArgs);
        } catch (NotFoundException e1) {
            return extraResources.getString(id, formatArgs);
        }
    }

    @NonNull
    @Override
    public String getQuantityString(int id, int quantity, Object... formatArgs) throws NotFoundException {
        try {
            return mainResources.getQuantityString(id, quantity, formatArgs);
        } catch (NotFoundException e1) {
            return extraResources.getQuantityString(id, quantity, formatArgs);
        }
    }

    @NonNull
    @Override
    public String getQuantityString(int id, int quantity) throws NotFoundException {
        try {
            return mainResources.getQuantityString(id, quantity);
        } catch (NotFoundException e1) {
            return extraResources.getQuantityString(id, quantity);
        }
    }

    @Override
    public CharSequence getText(int id, CharSequence def) {
        try {
            return mainResources.getText(id, def);
        } catch (NotFoundException e1) {
            return extraResources.getText(id, def);
        }
    }

    @NonNull
    @Override
    public CharSequence[] getTextArray(int id) throws NotFoundException {
        try {
            return mainResources.getTextArray(id);
        } catch (NotFoundException e1) {
            return extraResources.getTextArray(id);
        }
    }

    @NonNull
    @Override
    public String[] getStringArray(int id) throws NotFoundException {
        try {
            return mainResources.getStringArray(id);
        } catch (NotFoundException e1) {
            return extraResources.getStringArray(id);
        }
    }

    @NonNull
    @Override
    public int[] getIntArray(int id) throws NotFoundException {
        try {
            return mainResources.getIntArray(id);
        } catch (NotFoundException e1) {
            return extraResources.getIntArray(id);
        }
    }

    @NonNull
    @Override
    public TypedArray obtainTypedArray(int id) throws NotFoundException {
        try {
            return mainResources.obtainTypedArray(id);
        } catch (NotFoundException e1) {
            return extraResources.obtainTypedArray(id);
        }
    }

    @Override
    public float getDimension(int id) throws NotFoundException {
        try {
            return mainResources.getDimension(id);
        } catch (NotFoundException e1) {
            return extraResources.getDimension(id);
        }
    }

    @Override
    public int getDimensionPixelOffset(int id) throws NotFoundException {
        try {
            return mainResources.getDimensionPixelOffset(id);
        } catch (NotFoundException e1) {
            return extraResources.getDimensionPixelOffset(id);
        }
    }

    @Override
    public int getDimensionPixelSize(int id) throws NotFoundException {
        try {
            return mainResources.getDimensionPixelSize(id);
        } catch (NotFoundException e1) {
            return extraResources.getDimensionPixelSize(id);
        }
    }

    @Override
    public float getFraction(int id, int base, int pbase) {
        try {
            return mainResources.getFraction(id, base, pbase);
        } catch (NotFoundException e1) {
            return extraResources.getFraction(id, base, pbase);
        }
    }

    @Override
    public Drawable getDrawable(int id) throws NotFoundException {
        try {
            return mainResources.getDrawable(id);
        } catch (NotFoundException e1) {
            return extraResources.getDrawable(id);
        }
    }

    @Override
    public Drawable getDrawable(int id, @Nullable Theme theme) throws NotFoundException {
        try {
            return mainResources.getDrawable(id, theme);
        } catch (NotFoundException e1) {
            return extraResources.getDrawable(id, theme);
        }
    }

    @Nullable
    @Override
    public Drawable getDrawableForDensity(int id, int density) throws NotFoundException {
        try {
            return mainResources.getDrawableForDensity(id, density);
        } catch (NotFoundException e1) {
            return extraResources.getDrawableForDensity(id, density);
        }
    }

    @Nullable
    @Override
    public Drawable getDrawableForDensity(int id, int density, @Nullable Theme theme) {
        try {
            return mainResources.getDrawableForDensity(id, density, theme);
        } catch (NotFoundException e1) {
            return extraResources.getDrawableForDensity(id, density, theme);
        }
    }

    @Override
    public Movie getMovie(int id) throws NotFoundException {
        try {
            return mainResources.getMovie(id);
        } catch (NotFoundException e1) {
            return extraResources.getMovie(id);
        }
    }

    @Override
    public int getColor(int id) throws NotFoundException {
        try {
            return mainResources.getColor(id);
        } catch (NotFoundException e1) {
            return extraResources.getColor(id);
        }
    }

    @Override
    public int getColor(int id, @Nullable Theme theme) throws NotFoundException {
        try {
            return mainResources.getColor(id, theme);
        } catch (NotFoundException e1) {
            return extraResources.getColor(id, theme);
        }
    }

    @NonNull
    @Override
    public ColorStateList getColorStateList(int id) throws NotFoundException {
        try {
            return mainResources.getColorStateList(id);
        } catch (NotFoundException e1) {
            return extraResources.getColorStateList(id);
        }
    }

    @NonNull
    @Override
    public ColorStateList getColorStateList(int id, @Nullable Theme theme) throws NotFoundException {
        try {
            return mainResources.getColorStateList(id, theme);
        } catch (NotFoundException e1) {
            return extraResources.getColorStateList(id, theme);
        }
    }

    @Override
    public boolean getBoolean(int id) throws NotFoundException {
        try {
            return mainResources.getBoolean(id);
        } catch (NotFoundException e1) {
            return extraResources.getBoolean(id);
        }
    }

    @Override
    public int getInteger(int id) throws NotFoundException {
        try {
            return mainResources.getInteger(id);
        } catch (NotFoundException e1) {
            return extraResources.getInteger(id);
        }
    }

    @Override
    public float getFloat(int id) {
        try {
            return mainResources.getFloat(id);
        } catch (NotFoundException e1) {
            return extraResources.getFloat(id);
        }
    }

    @NonNull
    @Override
    public XmlResourceParser getLayout(int id) throws NotFoundException {
        try {
            return mainResources.getLayout(id);
        } catch (NotFoundException e1) {
            return extraResources.getLayout(id);
        }
    }

    @NonNull
    @Override
    public XmlResourceParser getAnimation(int id) throws NotFoundException {
        try {
            return mainResources.getAnimation(id);
        } catch (NotFoundException e1) {
            return extraResources.getAnimation(id);
        }
    }

    @NonNull
    @Override
    public XmlResourceParser getXml(int id) throws NotFoundException {
        try {
            return mainResources.getXml(id);
        } catch (NotFoundException e1) {
            return extraResources.getXml(id);
        }
    }

    @NonNull
    @Override
    public InputStream openRawResource(int id) throws NotFoundException {
        try {
            return mainResources.openRawResource(id);
        } catch (NotFoundException e1) {
            return extraResources.openRawResource(id);
        }
    }

    @NonNull
    @Override
    public InputStream openRawResource(int id, TypedValue value) throws NotFoundException {
        try {
            return mainResources.openRawResource(id, value);
        } catch (NotFoundException e1) {
            return extraResources.openRawResource(id, value);
        }
    }

    @Override
    public AssetFileDescriptor openRawResourceFd(int id) throws NotFoundException {
        try {
            return mainResources.openRawResourceFd(id);
        } catch (NotFoundException e1) {
            return extraResources.openRawResourceFd(id);
        }
    }

    @Override
    public void getValue(int id, TypedValue outValue, boolean resolveRefs) throws NotFoundException {
        try {
            mainResources.getValue(id, outValue, resolveRefs);
        } catch (NotFoundException e1) {
            extraResources.getValue(id, outValue, resolveRefs);
        }
    }

    @Override
    public void getValueForDensity(int id, int density, TypedValue outValue, boolean resolveRefs) throws NotFoundException {
        try {
            mainResources.getValueForDensity(id, density, outValue, resolveRefs);
        } catch (NotFoundException e1) {
            extraResources.getValueForDensity(id, density, outValue, resolveRefs);
        }
    }

    @Override
    public void getValue(String name, TypedValue outValue, boolean resolveRefs) throws NotFoundException {
        try {
            mainResources.getValue(name, outValue, resolveRefs);
        } catch (NotFoundException e1) {
            extraResources.getValue(name, outValue, resolveRefs);
        }
    }

    @Override
    public TypedArray obtainAttributes(AttributeSet set, int[] attrs) {
        try {
            return mainResources.obtainAttributes(set, attrs);
        } catch (NotFoundException e1) {
            return extraResources.obtainAttributes(set, attrs);
        }
    }

    @Override
    public void updateConfiguration(Configuration config, DisplayMetrics metrics) {
        try {
            mainResources.updateConfiguration(config, metrics);
        } catch (NotFoundException e1) {
            extraResources.updateConfiguration(config, metrics);
        }
    }

    @Override
    public DisplayMetrics getDisplayMetrics() {
        return mainResources.getDisplayMetrics();
    }

    @Override
    public Configuration getConfiguration() {
        return mainResources.getConfiguration();
    }

    @Override
    public int getIdentifier(String name, String defType, String defPackage) {
        try {
            return mainResources.getIdentifier(name, defType, defPackage);
        } catch (NotFoundException e1) {
            return extraResources.getIdentifier(name, defType, defPackage);
        }
    }

    @Override
    public String getResourceName(int resid) throws NotFoundException {
        try {
            return mainResources.getResourceName(resid);
        } catch (NotFoundException e1) {
            return extraResources.getResourceName(resid);
        }
    }

    @Override
    public String getResourcePackageName(int resid) throws NotFoundException {
        try {
            return mainResources.getResourcePackageName(resid);
        } catch (NotFoundException e1) {
            return extraResources.getResourcePackageName(resid);
        }
    }

    @Override
    public String getResourceTypeName(int resid) throws NotFoundException {
        try {
            return mainResources.getResourceTypeName(resid);
        } catch (NotFoundException e1) {
            return extraResources.getResourceTypeName(resid);
        }
    }

    @Override
    public String getResourceEntryName(int resid) throws NotFoundException {
        try {
            return mainResources.getResourceEntryName(resid);
        } catch (NotFoundException e1) {
            return extraResources.getResourceEntryName(resid);
        }
    }

    @Override
    public void parseBundleExtras(XmlResourceParser parser, Bundle outBundle) throws IOException, XmlPullParserException {
        try {
            mainResources.parseBundleExtras(parser, outBundle);
        } catch (NotFoundException e1) {
            extraResources.parseBundleExtras(parser, outBundle);
        }
    }

    @Override
    public void parseBundleExtra(String tagName, AttributeSet attrs, Bundle outBundle) throws XmlPullParserException {
        try {
            mainResources.parseBundleExtra(tagName, attrs, outBundle);
        } catch (NotFoundException e1) {
            extraResources.parseBundleExtra(tagName, attrs, outBundle);
        }
    }

    @Override
    public void addLoaders(@NonNull ResourcesLoader... loaders) {
        mainResources.addLoaders(loaders);
        extraResources.addLoaders(loaders);
    }

    @Override
    public void removeLoaders(@NonNull ResourcesLoader... loaders) {
        mainResources.removeLoaders(loaders);
        extraResources.removeLoaders(loaders);
    }
}
