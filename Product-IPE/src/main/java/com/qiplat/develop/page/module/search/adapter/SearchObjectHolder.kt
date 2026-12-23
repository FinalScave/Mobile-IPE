package com.qiplat.develop.page.module.search.adapter

import android.graphics.drawable.Drawable
import android.view.View
import com.chad.library.adapter.base.viewholder.BaseViewHolder
import com.qiplat.develop.R
import com.qiplat.open.ui.module.image.QiImageView
import com.qiplat.open.ui.module.text.QiTextView

class SearchObjectHolder(val view: View) : BaseViewHolder(view) {

    fun setIcon(drawable: Drawable?) {
        val iconView = getView<QiImageView>(R.id.item_search_object_icon)
        iconView.setImageDrawable(drawable)
    }

    fun setTitle(title: CharSequence?) {
        val titleView = getView<QiTextView>(R.id.item_search_object_title)
        titleView.text = title
    }

    fun setDescription(description: CharSequence?) {
        val descView = getView<QiTextView>(R.id.item_search_object_desc)
        descView.text = description
    }
}