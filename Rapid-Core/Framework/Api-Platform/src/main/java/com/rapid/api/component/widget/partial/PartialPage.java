package com.rapid.api.component.widget.partial;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import com.rapid.api.component.page.FragmentLifecycleEvent;

/**
 * 分部布局接口
 */
public interface PartialPage extends FragmentLifecycleEvent {
    void attachContext(Context context);

    /**
     * 创建视图
     */
    View onCreateView(Context context, ViewGroup container);

    /**
     * 视图创建完毕
     * @param view 视图
     */
    void onViewCreated(View view);

    /**
     * 构建到指定分部布局容器上
     * @param container 分部布局容器
     */
    void buildOn(PartialContainer container);

    /**
     * 获取Activity
     */
    Activity requireActivity();

    /**
     * 获取Context
     */
    Context requireContext();
}
