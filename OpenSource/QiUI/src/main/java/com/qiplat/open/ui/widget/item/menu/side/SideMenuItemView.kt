package com.qiplat.open.ui.widget.item.menu.side

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R
import com.qiplat.open.ui.util.VibratorUtils

/**
 * @description 侧边栏
 * @author haydar
 * @date 9/16/21 11:26 AM
 */
abstract class SideMenuItemView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayoutCompat(context, attrs, defStyleAttr) {
    protected var titleView: AppCompatTextView

    /**
     * 加载布局
     */
    abstract fun inflate()


    init {
        this.inflate()
        titleView = findViewById(R.id.menu_title)
        initAttrs(context, attrs)
    }

    @SuppressLint("Recycle", "CustomViewStyleable")
    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        attrs ?: return
        val typeArray: TypedArray =
            context.obtainStyledAttributes(attrs, R.styleable.SideMenuItemView)
        titleView.text = typeArray.getText(R.styleable.SideMenuItemView_menu_item_text)
    }


    fun setClick(listener: OnClickListener) {
        titleView.setOnClickListener {
            VibratorUtils.click(context)
            listener.onClick(this)
        }
    }

    fun setLongClick(listener: OnLongClickListener) {
        titleView.setOnLongClickListener {
            VibratorUtils.longClick(context)
            listener.onLongClick(this)
        }

    }

}