package com.qiplat.open.ui.module.button

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.TypedArray
import android.graphics.BitmapFactory
import android.util.AttributeSet
import android.view.Gravity
import android.widget.LinearLayout
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R
import com.qiplat.open.ui.util.DensityUtils

/**
 * @description 图标文字项，用在tab栏比较多
 * @author haydar
 * @date 9/3/21 12:44 AM
 */
class QiImageButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayoutCompat(context, attrs, defStyleAttr) {

    private var name: String? = null
    private var imageView: AppCompatImageView

    init {
        gravity = Gravity.CENTER
        setBackgroundResource(R.drawable.bac_card_no_bottom)
        imageView = AppCompatImageView(context)
        addView(imageView)
        val params = imageView.layoutParams
        params.width = DensityUtils.dipToPx(context, 24F)
        params.height = DensityUtils.dipToPx(context, 24F)
        imageView.layoutParams = params

        initAttrs(context, attrs)
    }

    @SuppressLint("Recycle")
    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        attrs ?: return
        // 获取属性
        val typeArray: TypedArray =
            context.obtainStyledAttributes(attrs, R.styleable.ImageTabButton)
        name = typeArray.getString(R.styleable.ImageTabButton_name)
        val resId = typeArray.getResourceId(R.styleable.ImageTabButton_src, 0)
        if (resId != 0) {
            imageView.setImageResource(resId)
        }
    }

    fun setWidth(width: Int) {
        val rootParams = layoutParams
        if (rootParams is LayoutParams) {
            rootParams.width = width
            layoutParams = rootParams
        } else if (rootParams is LinearLayout.LayoutParams) {
            rootParams.width = width
            layoutParams = rootParams
        }
    }

    fun setHeight(height: Int) {
        val rootParams = layoutParams
        if (rootParams is LayoutParams) {
            rootParams.height = height
            layoutParams = rootParams
        } else if (rootParams is LinearLayout.LayoutParams) {
            rootParams.height = height
            layoutParams = rootParams
        }
    }

    fun setWeight(weight: Float) {
        val rootParams = layoutParams
        if (rootParams is LayoutParams) {
            rootParams.weight = weight
            layoutParams = rootParams
        } else if (rootParams is LinearLayout.LayoutParams) {
            rootParams.weight = weight
            layoutParams = rootParams
        }
    }

    fun getName(): String? {
        return this.name
    }

    fun setName(name: String) {
        this.name = name
    }

    fun setImageBitmap(resId: Int) {
        imageView.setImageResource(resId)
    }

    fun setImageBitmap(path: String) {
        imageView.setImageBitmap(BitmapFactory.decodeFile(path))
    }

    fun setClick(listener: OnClickListener) {
        setOnClickListener(listener)
    }

    fun setLongClick(listener: OnLongClickListener) {
        setOnLongClickListener(listener)
    }

}