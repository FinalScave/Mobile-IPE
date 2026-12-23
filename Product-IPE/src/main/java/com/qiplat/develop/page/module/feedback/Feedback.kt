package com.qiplat.develop.page.module.feedback

import android.os.Bundle
import com.qiplat.develop.R
import com.rapid.android.ui.app.RapidBackActivity
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.text.QiTextView
import com.rapid.api.framework.common.intent.IntentKeys
import com.rapid.util.file.FileUtils
import com.rapid.api.ext.app.PageNames
import com.rapid.util.android.ContentUtils

class Feedback : RapidBackActivity() {

    private lateinit var feedbackText: QiTextView
    private lateinit var feedbackButton: QiButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.initialize(R.layout.activity_feedback, getString(R.string.title_feedback)) {
            finish()
        }
        mSetBackText(getString(R.string.title_back))
    }

    override fun initViews() {
        feedbackText = findViewById(R.id.feedback_info_view)
        feedbackButton = findViewById(R.id.feedback_button)

        //initViewStyles()

        val it = intent
        if (it != null) {
            val path = it.getStringExtra(IntentKeys.CRASH_LOG_PATH)
            if (path != null) {
                feedbackText.text = FileUtils.readFile(path)
            }
        }
        feedbackButton.setOnClickListener {
            ContentUtils.shareText(this, feedbackText.text.toString())
        }
    }
}