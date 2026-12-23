package com.qiplat.develop.framework.domain.editor.location

import android.graphics.drawable.Drawable
import android.view.View
import androidx.annotation.LayoutRes
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder
import com.qiplat.develop.R
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.kotlin.withService
import com.rapid.framework.data.document.Location

class LocationViewHolder(view: View) : BaseViewHolder(view) {
    fun setIcon(drawable: Drawable) {
        getView<AppCompatImageView>(R.id.item_definition_icon).setImageDrawable(drawable)
    }

    fun setName(name: String) {
        getView<AppCompatTextView>(R.id.item_definition_name).text = name
    }

    fun setDescription(text: String) {
        getView<AppCompatTextView>(R.id.item_definition_desc).text = text
    }
}

class LocationAdapter(
    @LayoutRes private val layoutResId: Int,
    `data`: MutableList<Location>? = null
) : BaseQuickAdapter<Location, LocationViewHolder>(layoutResId, `data`) {
    private var callback: (location: Location) -> Unit = {}

    override fun convert(holder: LocationViewHolder, item: Location) {
        val virtualFile = item.virtualFile
        withService(CommonServiceKeys.ICON) {
            val drawable = getFileIcon(virtualFile.extension).newDrawable()
            holder.setIcon(drawable)
        }
        holder.setName(virtualFile.name)
        holder.setDescription("${item.range.start.line + 1}")
        holder.itemView.setOnClickListener {
            callback.invoke(item)
        }
    }

    override fun createBaseViewHolder(view: View): LocationViewHolder {
        return LocationViewHolder(view)
    }

    fun setCallback(callback: (location: Location) -> Unit) {
        this.callback = callback
    }
}