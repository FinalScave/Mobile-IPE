package com.qiplat.open.ui.widget.bar

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.widget.AppCompatTextView
import com.qiplat.open.ui.R
import com.qiplat.open.ui.util.DensityUtils
import com.qiplat.open.ui.util.ViewUtils

/**
 * 符号输入栏
 * @author Scave
 */
class QiOperatorInputBar @JvmOverloads constructor(
    private val context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : FrameLayout(context, attrs, defStyle) {
    companion object {
        private const val OPERATOR_WIDTH = 36f
    }

    private val rootView: ViewGroup

    init {
        inflate(context, R.layout.widget_operator_input_bar, this)
        rootView = findViewById(R.id.operator_bar_linear_root)
    }

    fun addOperatorToFront(`operator`: Char, listener: OnOperatorClickListener?) {
        val params = ViewGroup.LayoutParams(DensityUtils.dipToPx(context, OPERATOR_WIDTH), -1)
        val opView = createTextView(context, `operator`, listener)
        rootView.addView(opView, 0, params)
    }

    fun setOperators(operators: CharArray, listener: OnOperatorClickListener?) {
        rootView.removeAllViews()
        for (`operator` in operators) {
            val opView = createTextView(context, `operator`, listener)
            rootView.addView(opView, DensityUtils.dipToPx(context, OPERATOR_WIDTH), -1)
        }
    }

    private fun createTextView(
        context: Context,
        ch: Char,
        listener: OnOperatorClickListener?
    ): TextView {
        return AppCompatTextView(context).apply {
            textSize = 20f
            text = ch.toString()
            gravity = Gravity.CENTER
            ViewUtils.setBackgroundAttr(this, android.R.attr.selectableItemBackground)
            setOnClickListener {
                listener?.onClick(ch)
            }
        }
    }

    interface OnOperatorClickListener {
        fun onClick(ch: Char)
    }
}
