package com.qiplat.open.ui.widget.menu

import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.annotation.CallSuper
import androidx.annotation.IdRes
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity


/**
 * @description 弹出菜单
 * @author haydar
 * @date 9/12/21 5:45 PM
 */
abstract class AbstractQiPopWindow : IQiPopWindow, PopupWindow() {
    protected lateinit var view: View
    protected lateinit var activity: AppCompatActivity
    protected lateinit var startView: View
    protected lateinit var rootView: View

    @CallSuper
    override fun build(activity: AppCompatActivity, startView: View): AbstractQiPopWindow {
        this.activity = activity
        this.startView = startView
        return this
    }

    /**
     * 初始化
     */
    protected fun initialize(@LayoutRes layout: Int, @IdRes rootId: Int) {
        val inflater = LayoutInflater.from(activity)
        view = inflater.inflate(layout, null)
        // 设置View
        this.contentView = view
        // 设置弹出窗口的宽
        this.width = ViewGroup.LayoutParams.MATCH_PARENT
        // 设置弹出窗口的高
        this.height = ViewGroup.LayoutParams.MATCH_PARENT
        // 设置弹出窗口可
        this.isFocusable = true
        this.isOutsideTouchable = true
        // 设置动画
//        this.setAnimationStyle(R.style.mainPopupMenu);
        // 设置背景透明
        setBackgroundDrawable(ColorDrawable(0x00000000))
        initOnClick(rootId)
    }

    /**
     * 初始化监听器
     */
    @CallSuper
    protected open fun initOnClick(@IdRes rootId: Int) {
        rootView = view.findViewById(rootId)
        rootView.setOnClickListener {
            this.dismissMenu()
        }
    }
}