package com.qiplat.develop.page.module.browser.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.qiplat.develop.R
import com.qiplat.open.ui.app.QiActivity
import com.rapid.android.ui.app.RapidFragment
import com.rapid.android.ui.widget.webkit.X5WebView
import com.rapid.api.framework.common.intent.IntentKeys

/**
 * X5内核
 * @author haydar
 */
class BrowserX5Fragment : RapidFragment(), IBrowser {

    private lateinit var webView: X5WebView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_x5_browser, container, false)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        webView = view.findViewById(R.id.web_view)
        // 主题
        webView.setDayOrNight(!appTheme.isDarkTheme)
        checkLaunchWithBundleUrl()
    }

    override fun goForward() {
        if (webView.canGoForward()) {
            webView.goForward()
        }
    }

    override fun goBackward() {
        if (webView.canGoBack()) {
            webView.goBack()
        }
    }

    override fun onBack() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            (requireActivity() as QiActivity).mFinish()
        }
    }

    private fun checkLaunchWithBundleUrl() {
        val arguments = arguments
        val url = arguments?.run {
            getString(IntentKeys.WEB_URL) ?: "https://www.qiplat.com"
        }
        setArguments(null)
        webView.loadUrl(url)
    }
}
