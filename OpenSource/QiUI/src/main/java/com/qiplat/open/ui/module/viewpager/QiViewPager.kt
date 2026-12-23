package com.qiplat.open.ui.module.viewpager

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.viewpager.widget.ViewPager

class QiViewPager @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ViewPager(context, attrs) {

    private var enabledScroll = true

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        return if (enabledScroll) super.onTouchEvent(event) else false
    }

    override fun onInterceptTouchEvent(event: MotionEvent?): Boolean {
        return if (enabledScroll) super.onInterceptTouchEvent(event) else false
    }

    /**
     * 设置是否可左右滑动
     */
    fun setScrollEnabled(enabled: Boolean) {
        this.enabledScroll = enabled
    }

    /**
     * 展示指定索引页面
     */
    fun showPage(index: Int) {
        setCurrentItem(index, true)
    }
}