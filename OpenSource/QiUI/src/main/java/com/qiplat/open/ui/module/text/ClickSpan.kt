package com.qiplat.open.ui.module.text

import android.text.TextPaint
import android.text.style.ClickableSpan
import android.view.View

class ClickSpan(private val mRunnable: Runnable, private val mUnderline: Boolean) :
    ClickableSpan() {
    override fun onClick(view: View) {
        mRunnable.run()
    }

    override fun updateDrawState(ds: TextPaint) {
        super.updateDrawState(ds)
        ds.isUnderlineText = mUnderline
    }
}