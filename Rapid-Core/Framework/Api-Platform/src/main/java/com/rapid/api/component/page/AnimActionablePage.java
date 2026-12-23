package com.rapid.api.component.page;

import android.content.Intent;
import android.util.Pair;
import android.view.View;

/**
 * 具有动画的可操作Activity
 * @author Scave
 */
public interface AnimActionablePage extends ActionablePage {
    /**
     * 通用跳转页面
     * @param intent 数据
     * @param pairs 键值对
     */
    void mStartActivity(Intent intent, Pair<View, String>... pairs);

    /**
     * 跳转界面并要求有返回结果
     * @param intent 数据
     * @param requestCode 请求码
     * @param pairs 键值对
     */
    void mStartActivityForResult(Intent intent, int requestCode, Pair<View, String>... pairs);

    /**
     * 通用返回上级
     */
    void mFinish();
}
