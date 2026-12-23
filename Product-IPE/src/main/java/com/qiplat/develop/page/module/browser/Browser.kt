package com.qiplat.develop.page.module.browser

import android.annotation.SuppressLint
import android.os.Bundle
import com.rapid.api.ext.app.PageNames
import com.rapid.api.framework.common.intent.IntentKeys
import com.qiplat.develop.R
import com.rapid.android.ui.app.RapidBackActivity
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.develop.page.module.browser.fragment.BrowserX5Fragment


class Browser : RapidBackActivity() {

    private val browserFragment: BrowserX5Fragment = BrowserX5Fragment()
    private lateinit var forwardBtn: QiButton
    private lateinit var backwardBtn: QiButton

    @SuppressLint("NonConstantResourceId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.initialize(R.layout.activity_browser, R.string.title_browser)
        initFragment()
        showHeader(false)
    }

    private fun initFragment() {
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        // 加载浏览器布局
        val it = intent
        val url = it.getStringExtra(IntentKeys.WEB_URL)
        val bundle = if (url == null) null else {
            Bundle().also {
                it.putString(IntentKeys.WEB_URL, url)
            }
        }
        browserFragment.arguments = bundle
        fragmentTransaction.add(R.id.web_view_fragment, browserFragment)
        // 提交事务
        fragmentTransaction.commit()
    }


    override fun initViews() {
        this.forwardBtn = findViewById(R.id.browser_forward)
        this.backwardBtn = findViewById(R.id.browser_backward)
        forwardBtn.setOnClickListener {
            browserFragment.goForward()
        }
        backwardBtn.setOnClickListener {
            browserFragment.goBackward()
        }
    }

    override fun onBackPressed() {
        browserFragment.onBack()
    }
}