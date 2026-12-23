package com.rapid.api.component.net;

import java.io.File;

/**
 * 下载器接口
 * @author Scave
 */
public interface Downloader {

    /**
     * 下载指定文件
     * @param url 地址
     * @param saveFile 保存文件
     * @param listener 下载监听器
     */
    void download(String url, File saveFile, OnDownloadListener listener);

    interface OnDownloadListener {
        void onProgress(long bytesRead, long contentLength);
        void onSuccess();
        void onFailure(Exception e);
    }
}
