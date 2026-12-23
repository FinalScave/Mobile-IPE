package com.rapid.api.component.net;

import java.io.File;

/**
 * 上传器接口
 * @author Scave
 */
public interface Uploader {

    /**
     * 下载指定文件
     * @param url 地址
     * @param file 保存文件
     * @param listener 下载监听器
     */
    void upload(String url, File file, OnUploadListener listener);

    interface OnUploadListener {
        void onProgress(long bytesWritten, long contentLength);
        void onSuccess();
        void onFailure(Exception e);
    }
}
