package com.qiplat.open.ui.module.text

import android.content.Context
import android.text.Html
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ForegroundColorSpan
import android.text.style.URLSpan
import android.util.AttributeSet
import com.qiplat.open.ui.R

/**
 * @author haydar
 * @description 文本框基本实现
 * @date 2024/04/18
 */
class QiRichTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : QiTextView(context, attrs, defStyleAttr) {
    private var globalLinkTextUnderline: Boolean = true
    private var optionsMap: MutableMap<String, ClickOption> = mutableMapOf()
    private var content: String

    init {
        // 获取属性
        val typedArray =
            context.obtainStyledAttributes(attrs, R.styleable.QiRichTextView, defStyleAttr, 0)
        globalLinkTextUnderline =
            typedArray.getBoolean(R.styleable.QiRichTextView_linkUnderline, false)
        try {
            content = text.toString()
            initialize()
        } finally {
            typedArray.recycle()
        }
    }

    fun initialize() {
        // 初始化span
        initOptions()
    }


    /**
     * 配置事件
     */
    fun setOptions(options: MutableMap<String, ClickOption>) {
        optionsMap = options
        initOptions()
    }

    /**
     * 配置文字和事件
     */
    fun setOptions(text: String, options: MutableMap<String, ClickOption>) {
        this.content = text
        setOptions(options)
    }


    private fun initOptions() {
        val html = Html.fromHtml(content)
        val spans = html.getSpans(0, content.length, URLSpan::class.java)
        val builder = SpannableStringBuilder(html)
        builder.clearSpans()
        for (span in spans) {
            // 获取用户配置
            val option = optionsMap[span.url]
            // 如果有配置
            if (option != null) {
                // 设置点击事件
                builder.setSpan(
                    ClickSpan(
                        option.runnable,
                        if (option.underline != null) option.underline!! else globalLinkTextUnderline
                    ),
                    html.getSpanStart(span),
                    html.getSpanEnd(span),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                // 设置颜色
                builder.setSpan(
                    ForegroundColorSpan(if (option.color != 0) option.color else linkTextColors.defaultColor),
                    html.getSpanStart(span),
                    html.getSpanEnd(span), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                continue
            }
            // 设置空点击事件
            builder.setSpan(
                ClickSpan({ }, globalLinkTextUnderline),
                html.getSpanStart(span),
                html.getSpanEnd(span),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            // 如果没有配置则默认生成
            builder.setSpan(
                ForegroundColorSpan(linkTextColors.defaultColor),
                html.getSpanStart(span),
                html.getSpanEnd(span), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        text = builder
        movementMethod = LinkMovementMethod.getInstance()
    }

}