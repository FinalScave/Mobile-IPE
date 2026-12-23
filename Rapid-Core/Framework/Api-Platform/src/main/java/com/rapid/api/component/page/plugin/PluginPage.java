package com.rapid.api.component.page.plugin;

import android.app.Activity;

import com.rapid.api.component.page.ActionablePage;
import com.rapid.api.component.page.ActivityFunction;
import com.rapid.api.component.page.ActivityEvent;

/**
 * 插件窗口
 * @author Scave
 */

public interface PluginPage extends ActivityFunction, ActivityEvent, ActionablePage {
    /**
     * 获取当前所处Activity
     * @return Activity实例
     */
    Activity getActivity();

    /**
     * 设置当前所处Activity
     * @param activity Activity对象
     */
    void attachActivity(Activity activity);

    /**
     * 返回
     * @return 返回真执行返回，返回假不执行返回
     */
    boolean onBack();
}
