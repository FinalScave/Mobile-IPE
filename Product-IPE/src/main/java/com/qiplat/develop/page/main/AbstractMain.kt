package com.qiplat.develop.page.main

import android.content.Intent
import android.util.Pair
import android.view.View
import com.qiplat.develop.R
import com.rapid.android.ui.app.RapidActivity
import com.qiplat.open.ui.module.bar.QiToolBar
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.progress.QiProgressBar
import com.qiplat.open.ui.module.text.QiTextView

/**
 * @description 为了保持Main界面的简洁性
 * @author Tiecode Project Team
 * @date 9/5/21 11:02 PM
 */
abstract class AbstractMain : RapidActivity() {
    private lateinit var toolBar: QiToolBar
    private lateinit var topBarLayout: QiLinearLayout
    private lateinit var topBarTextView: QiTextView
    private lateinit var topBarProgressView: QiProgressBar

    override fun initialize(layoutId: Int, title: String) {
        super.initialize(layoutId, title)
        toolBar = findViewById(R.id.main_toolbar)
        topBarLayout = findViewById(R.id.top_bar_layout)
        topBarTextView = findViewById(R.id.top_bar_title)
        topBarProgressView = findViewById(R.id.top_bar_progress)
        setSupportActionBar(toolBar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    override fun mStartActivity(intent: Intent, vararg pairs: Pair<View, String>) {
        super.mStartActivity(intent,
            Pair.create(topBarTextView, "top_bar_title_transition"),
            *pairs)
    }

    override fun mStartActivityForResult(
        intent: Intent,
        requestCode: Int,
        vararg pairs: Pair<View, String>,
    ) {
        super.mStartActivityForResult(intent,
            requestCode,
            Pair.create(topBarTextView, "top_bar_title_transition"),
            *pairs)
    }

    override fun mGetTopBarView(): View {
        return topBarLayout
    }

    override fun mGetTitle(): String {
        return topBarTextView.text.toString()
    }

    override fun mSetProgressVisibility(visibility: Boolean) {
        val visible = if (visibility) View.VISIBLE else View.GONE
        topBarProgressView.visibility = visible
    }

    override fun mSetTitle(str: String) {
        topBarTextView.text = str
    }
}