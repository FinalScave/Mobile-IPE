package com.rapid.api.framework.common.intent;

import android.net.Uri;

/**
 * 指定后缀名的导入文件选项
 */
public abstract class SuffixedIntentLaunchHandler implements IntentLaunchHandler {
    /**
     * 获取该导入文件选项支持的文件后缀
     * @return 文件后缀，如 .txt java
     */
    public abstract String getSupportedSuffix();

    @Override
    public boolean canHandleFile(String path) {
        return path.endsWith(getSupportedSuffix());
    }

    @Override
    public boolean canHandleFile(Uri uri) {
        return uri.getPath().endsWith(getSupportedSuffix());
    }
}
