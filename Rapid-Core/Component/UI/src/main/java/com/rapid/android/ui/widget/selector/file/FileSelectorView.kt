package com.rapid.android.ui.widget.selector.file

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import com.qiplat.open.ui.widget.selector.file.DefaultIconProvider
import com.qiplat.open.ui.widget.selector.file.FileItem
import com.qiplat.open.ui.widget.selector.file.QiFileSelectorView
import com.rapid.api.Platform
import com.rapid.api.framework.common.CommonServiceKeys

class FileSelectorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.listViewStyle
): QiFileSelectorView(context, attrs, defStyleAttr) {
    init {
        adapter.setIconProvider(RapidIconProvider(context))
    }
}

class RapidIconProvider(context: Context): DefaultIconProvider(context) {
    override fun provideIcon(fileItem: FileItem): Drawable {
        val iconService = Platform.getService(CommonServiceKeys.ICON)
        return iconService.getFileIcon(fileItem.extension).drawable
    }
}