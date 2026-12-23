package com.rapid.program.impl.android.dynamic;

import android.app.Activity;
import android.content.pm.ActivityInfo;

/**
 * 默认Activity选择器
 * @author Scave
 */
public class DefaultActivitySelector implements ActivitySelector {

    private static ActivitySelector DEFAULT = new DefaultActivitySelector();

    @Override
    public Class<? extends Activity> selectDynamicActivity(ActivityInfo pluginActivityInfo) {
        return DynamicActivity.class;
    }

    public static ActivitySelector getDefault() {
        return DEFAULT;
    }
}
