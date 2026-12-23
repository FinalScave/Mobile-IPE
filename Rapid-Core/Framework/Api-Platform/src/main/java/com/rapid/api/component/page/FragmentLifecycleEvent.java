package com.rapid.api.component.page;

import android.content.Intent;

import androidx.annotation.Nullable;

/**
 * Fragment生命周期
 * @author Scave
 */
public interface FragmentLifecycleEvent {

    /**
     * 暂停活动
     */
    void onPause();

    /**
     * 停止活动
     */
    void onStop();

    /**
     * 恢复活动
     */
    void onResume();

    /**
     * 销毁活动
     */
    void onDestroy();

    /**
     * 窗口回调
     * @param requestCode 请求码
     * @param resultCode 结果码
     * @param data 数据信息
     */
    void onActivityResult(int requestCode, int resultCode, @Nullable Intent data);
}
