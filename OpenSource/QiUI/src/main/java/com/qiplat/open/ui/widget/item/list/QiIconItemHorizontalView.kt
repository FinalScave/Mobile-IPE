package com.qiplat.open.ui.widget.item.list

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R

class QiIconItemHorizontalView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): LinearLayoutCompat(context, attrs, defStyleAttr) {
    private var layout: LinearLayoutCompat
    private var imageView: AppCompatImageView
    private var titleView: AppCompatTextView

    init {
        LayoutInflater.from(context).inflate(R.layout.widget_horizontal_icon_item, this, true)
        titleView = findViewById(R.id.icon_item_title)
        imageView = findViewById(R.id.icon_item_img)
        layout = findViewById(R.id.icon_item_layout)
        initAttrs(context, attrs)
    }

    @SuppressLint("Recycle", "CustomViewStyleable")
    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        attrs ?: return
        val typeArray: TypedArray =
            context.obtainStyledAttributes(attrs, R.styleable.IconItemHorizontal)
        val resources =
            typeArray.getResourceId(
                R.styleable.IconItemHorizontal_icon_item_horizontal_src,
                R.drawable.ic_arrow
            )
        imageView.setImageResource(resources)
        titleView.text =
            typeArray.getText(R.styleable.IconItemHorizontal_icon_item_horizontal_title)
    }

    fun setClick(listener: OnClickListener) {
        layout.setOnClickListener(listener)
    }

    fun setLongClick(listener: OnLongClickListener) {
        layout.setOnLongClickListener(listener)
    }
}