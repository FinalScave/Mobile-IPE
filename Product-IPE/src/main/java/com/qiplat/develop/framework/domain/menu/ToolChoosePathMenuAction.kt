package com.qiplat.develop.framework.domain.menu

import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.selector.file.FileItem
import com.rapid.android.ui.app.RapidActivity
import com.rapid.android.ui.widget.dialog.FileSelectorDialog
import com.rapid.api.framework.domain.menu.DomainMenuAction
import com.rapid.framework.data.DataHolder

class ToolChoosePathMenuAction: BaseDomainMenuAction(){
    override fun getParentId(): String = DomainMenuAction.ID_TOOL

    override fun getId(): String = DomainMenuAction.ID_TOOL_CHOOSE_PATH

    override fun getTitle(): String = applicationContext.getString(R.string.menu_domain_tool_choose_path)

    override fun getIcon(): Drawable? = ContextCompat.getDrawable(activity, R.drawable.ic_domain_menu_path)

    override fun perform(args: DataHolder?) {
        val dialog = FileSelectorDialog(activity)
        dialog.setTitle(R.string.menu_domain_tool_choose_path)
        dialog.setOnPathSelectListener(object : FileSelectorDialog.OnPathSelectListener {
            override fun onFileSelect(file: FileItem) {
                val clip = activity.getSystemService(RapidActivity.CLIPBOARD_SERVICE) as ClipboardManager
                val path = ClipData.newPlainText("file_path", file.path)
                clip.setPrimaryClip(path)
            }
        })
        dialog.show()
    }
}