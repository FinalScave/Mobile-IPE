package com.rapid.api.graphics.icon;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.CommonDataKeys;

import java.io.IOException;
import java.io.InputStream;

public class AssetIcon implements Icon {
    private final Drawable drawable;

    public AssetIcon(Context context, String fileName) throws IOException {
        InputStream inputStream = context.getAssets().open(fileName);
        this.drawable = Drawable.createFromStream(inputStream, fileName);
        inputStream.close();
    }

    public AssetIcon(String fileName) throws IOException {
        Context context = Platform.getData(CommonDataKeys.APPLICATION_CONTEXT);
        InputStream inputStream = context.getAssets().open(fileName);
        this.drawable = Drawable.createFromStream(inputStream, fileName);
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
