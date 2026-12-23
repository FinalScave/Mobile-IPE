package com.rapid.android.ui.widget.webkit

import android.content.Context
import android.util.AttributeSet
import androidx.collection.ArrayMap
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.android.ui.R
import com.rapid.api.Platform
import com.rapid.program.impl.js.x5.X5JSBridge
import com.rapid.util.android.ContentUtils
import com.tencent.smtt.export.external.TbsCoreSettings
import com.tencent.smtt.export.external.interfaces.SslError
import com.tencent.smtt.export.external.interfaces.SslErrorHandler
import com.tencent.smtt.export.external.interfaces.WebResourceRequest
import com.tencent.smtt.sdk.QbSdk
import com.tencent.smtt.sdk.WebSettings
import com.tencent.smtt.sdk.WebView
import com.tencent.smtt.sdk.WebViewClient

open class X5WebView @JvmOverloads constructor(
    private val context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : WebView(context, attrs, defStyleAttr) {
    companion object {
        @JvmStatic
        fun initX5Core() {
            QbSdk.initX5Environment(Platform.getApplicationContext(), object :
                QbSdk.PreInitCallback {
                override fun onCoreInitFinished() {
                    // 内核初始化完成，可能为系统内核，也可能为系统内核
                }

                override fun onViewInitFinished(b: Boolean) {
                }
            })
            QbSdk.setDownloadWithoutWifi(true)
            val map: MutableMap<String, Any> = ArrayMap()
            map[TbsCoreSettings.TBS_SETTINGS_USE_SPEEDY_CLASSLOADER] = true
            map[TbsCoreSettings.TBS_SETTINGS_USE_DEXLOADER_SERVICE] = true
            QbSdk.initTbsSettings(map)
        }
    }

    init {
        // 配置
        val settings = this.settings
        settings.javaScriptEnabled = true
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.useWideViewPort = true
        settings.domStorageEnabled = true
        settings.mixedContentMode = WebSettings.LOAD_NORMAL
        settings.setSupportZoom(true)
        settings.setAppCacheEnabled(true)
        settings.builtInZoomControls = true
        this.webViewClient = X5WebViewClient()
        // 注册JSBridge
        X5JSBridge.register(context.applicationContext, this)
    }

    inner class X5WebViewClient : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
            checkUrlOpen(view, url)
            return true
        }

        override fun shouldOverrideUrlLoading(
            view: WebView,
            request: WebResourceRequest
        ): Boolean {
            val url = request.url.toString()
            checkUrlOpen(view, url)
            return true
        }

        override fun onReceivedSslError(p0: WebView?, p1: SslErrorHandler?, p2: SslError?) {
            p1?.proceed()
        }

        private fun checkUrlOpen(view: WebView, url: String) {
            if (url.startsWith("http://")
                || url.startsWith("https://")
                || url.startsWith("file://")
                || url.startsWith("content://")
            ) {
                view.loadUrl(url)
            } else {
                queryOpen(url)
            }
        }

        private fun queryOpen(url: String) {
            val dialog = QiBottomDialog.make(context)
            dialog.setTitle(R.string.dialog_title_open_url)
            dialog.setContent(context.getString(R.string.dialog_content_open_url, url))
            dialog.setPositiveButton(R.string.dialog_button_ok) {
                ContentUtils.openUri(context, url)
                dialog.dismiss()
            }
        }
    }
}