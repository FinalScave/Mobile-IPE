package com.rapid.program.impl.android.dynamic;

import android.app.Activity;
import android.content.pm.ActivityInfo;

/**
 * @author Lody
 * @version 1.0
 */
public interface ActivitySelector {

    Class<? extends Activity> selectDynamicActivity(ActivityInfo pluginActivityInfo);

}
