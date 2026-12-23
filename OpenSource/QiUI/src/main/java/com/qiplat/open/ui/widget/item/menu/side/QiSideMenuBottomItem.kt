package com.qiplat.open.ui.widget.item.menu.side

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.qiplat.open.ui.R

/**
 * @description 侧边栏顶部
 * @author haydar
 * @date 9/16/21 11:20 AM
 */
class QiSideMenuBottomItem @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): SideMenuItemView(context, attrs, defStyleAttr) {

    override fun inflate() {
        LayoutInflater.from(context).inflate(R.layout.widget_menu_side_bottom, this, true)
    }

}