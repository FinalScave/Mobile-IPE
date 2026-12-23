package com.rapid.extension.impl.activation.common;

import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.jvm.PluginWrapper;
import com.rapid.util.thirdparty.json.JSONUtils;
import com.rapid.framework.extension.point.BaseJSONActivator;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;

/**
 * 图标扩展点激活器
 */
public class IconActivator extends BaseJSONActivator {

    @Override
    public void activate(PluginWrapper<?, ?> wrapper, JSONObject data) throws Exception {
        IconService provider = Platform.getService(CommonServiceKeys.ICON);
        String iconPath = data.getString("path");
        assertConfigNotNull(iconPath, "path");
        InputStream iconStream;
        if (iconPath.startsWith("assets/") && wrapper instanceof DvmPluginDescriptor) {
            iconPath = iconPath.substring(7);
            DvmPluginDescriptor descriptor = (DvmPluginDescriptor) wrapper.getDescriptor();
            iconStream = descriptor.getApplication().getAssets().open(iconPath);
        } else {
            iconStream = wrapper.getDescriptor().getClassLoader().getResourceAsStream(iconPath);
        }
        Drawable drawable = BitmapDrawable.createFromStream(iconStream, iconPath);
        iconStream.close();
        String key = data.optString("key", null);
        if (key != null) {
            provider.putIcon(key, drawable);
        }
        Object fileTypes = data.opt("fileType");
        if (fileTypes == null) {
            fileTypes = data.opt("fileTypes");
        }
        if (fileTypes instanceof String) {
            provider.putFileIcon(drawable, (String) fileTypes);
        } else if (fileTypes instanceof JSONArray) {
            JSONUtils.forEachString((JSONArray) fileTypes, s -> {
                provider.putFileIcon(drawable, s);
            });
        }
    }
}
