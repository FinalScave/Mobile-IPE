package com.qiplat.open.ui.widget.menu

import android.graphics.drawable.BitmapDrawable
import com.qiplat.open.ui.util.ImageUtils
import com.qiplat.open.ui.util.ViewUtils


/**
 * @description 高斯模糊的弹出菜单
 * @author haydar
 * @date 9/12/21 5:41 PM
 */
abstract class AbstractQiBlurPopWindow : AbstractQiPopWindow() {

    /**
     * 背景模糊实现
     */
    protected fun applyBlur(): Boolean {
        var bitmap = ViewUtils.getScreenShots(activity, false)
        bitmap = ImageUtils.scaleBitmap(bitmap, 0.20f)
        bitmap = ImageUtils.doBlur(bitmap, 15, true)
        rootView.background = BitmapDrawable(activity.resources, bitmap)
        return true
    }
}