package com.qiplat.open.ui.widget.item.menu.large

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.qiplat.open.ui.R

/**
 * @description 大菜单常用的图标在中间的控件
 * @author haydar
 * @date 8/6/21 3:06 AM
 */
class MenuCenterItemView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): LargeMenuItemView(context, attrs, defStyleAttr) {

    override fun inflate() {
        LayoutInflater.from(context).inflate(R.layout.widget_menu_center_item, this, true)
    }
}