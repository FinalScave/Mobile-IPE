package com.qiplat.open.ui.module.spinner

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatSpinner
import androidx.appcompat.widget.ListPopupWindow
import com.qiplat.open.ui.R

/**
 * @author xiue
 * @description
 * @date 2021/8/22
 */
class QiSpinner @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.spinnerStyle
) : AppCompatSpinner(context, attrs, defStyleAttr) {
    private var dropDownHeight: Int = 0

    /**
     * 取下降高度
     * @return 高度
     */
    fun getDropDownHeight(): Int {
        return dropDownHeight
    }

    /**
     * 置下降高度
     * @param height 高度
     */
    fun setDropDownHeight(height: Int) {
        val mPopupField = javaClass.superclass.getDeclaredField("mPopup")
        mPopupField.isAccessible = true
        val mPopup = mPopupField.get(this)
        if (mPopup is ListPopupWindow) {
            mPopup.height = height
        }
        dropDownHeight = height
    }
}