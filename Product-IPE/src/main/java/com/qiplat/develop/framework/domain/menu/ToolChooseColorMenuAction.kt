package com.qiplat.develop.framework.domain.menu

import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction
import com.qiplat.develop.R
import com.rapid.android.ui.widget.dialog.ColorPickerDialog
import com.rapid.api.framework.domain.menu.DomainMenuAction
import com.rapid.framework.data.DataHolder
import com.rapid.util.android.ContentUtils

class ToolChooseColorMenuAction: BaseDomainMenuAction() {
    override fun getParentId(): String = DomainMenuAction.ID_TOOL

    override fun getId(): String = DomainMenuAction.ID_TOOL_CHOOSE_COLOR

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_tool_choose_color)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_domain_menu_color)

    override fun perform(args: DataHolder?) {
        val dialog = ColorPickerDialog(activity)
        dialog.setOnColorPickListener { colorInt, colorHex, colorString ->
            ContentUtils.copyText(activity, colorString)
        }
        dialog.setTitle(R.string.menu_domain_tool_choose_color)
        dialog.setCancelable(false)
        dialog.show()
    }
}