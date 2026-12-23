package com.qiplat.open.ui.widget.item.menu.large

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R

/**
 * @description 大菜单常用的图标控件
 * @author haydar
 * @date 8/6/21 3:06 AM
 */
abstract class LargeMenuItemView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): LinearLayoutCompat(context, attrs, defStyleAttr) {
    protected var layout: LinearLayoutCompat
    protected var imageView: AppCompatImageView
    protected var titleView: AppCompatTextView

    /**
     * 加载布局
     */
    abstract fun inflate()


    init {
        this.inflate()
        titleView = findViewById(R.id.menu_title)
        imageView = findViewById(R.id.menu_image)
        layout = findViewById(R.id.menu_layout)

        initAttrs(context, attrs)
    }

    @SuppressLint("Recycle", "CustomViewStyleable")
    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        attrs ?: return
        val typeArray: TypedArray = context.obtainStyledAttributes(attrs, R.styleable.LargeMenuItemView)
        val resources =
            typeArray.getResourceId(R.styleable.LargeMenuItemView_menu_item_src,
                R.drawable.ic_arrow)
        imageView.setImageResource(resources)
        titleView.text = typeArray.getText(R.styleable.LargeMenuItemView_menu_item_title)
    }


    fun setClick(listener: OnClickListener) {
        layout.setOnClickListener(listener)
    }

    fun setLongClick(listener: OnLongClickListener) {
        layout.setOnLongClickListener(listener)
    }
}