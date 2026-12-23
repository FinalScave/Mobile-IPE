package com.qiplat.open.ui.widget.menu

import android.view.View
import androidx.appcompat.app.AppCompatActivity

/**
 * @description
 * @author haydar
 * @date 9/12/21 5:43 PM
 */
interface IQiPopWindow {
    /**
     * 构造器
     */
    fun build(activity: AppCompatActivity, startView: View): IQiPopWindow

    fun showMenu()

    fun dismissMenu()
}