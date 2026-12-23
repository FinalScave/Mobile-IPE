package com.rapid.api.component.page;

import android.content.Intent;

/**
 * onActivityResult回调
 */
public interface ActivityResultCallback {
    /**
     * onActivityResult时触发该回调
     * @param requestCode 请求码
     * @param resultCode 结果码
     * @param data 回调数据
     */
    void onActivityResult(int requestCode, int resultCode, Intent data);
}
