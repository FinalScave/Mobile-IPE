package com.qiplat.open.ui.widget.bar

import android.content.Context
import android.graphics.drawable.Drawable
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.image.QiImageView
import com.qiplat.open.ui.module.text.QiEditText
import com.qiplat.open.ui.module.text.QiTextView

class QiFindingOperationBar @JvmOverloads constructor(
    private val context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : FrameLayout(context, attrs, defStyle) {
    private val findingInputView: QiEditText
    private val findingCaseView: QiImageView
    private val findingRegexView: QiImageView
    private val findingPrevView: QiImageView
    private val findingNextView: QiImageView
    private val replacingRootView: ViewGroup
    private val replacingInputView: QiEditText
    private val replacingCurrentView: QiTextView
    private val replacingAllView: QiTextView

    private val findControlBac1: Drawable?
    private val findControlBac2: Drawable?

    private var ignoreCase = true
    private var useRegex = true
    private var presentation: FindingPresentation? = null

    init {
        inflate(context, R.layout.widget_finding_operation_bar, this)
        this.findingInputView = findViewById(R.id.finding_input)
        this.findingCaseView = findViewById(R.id.finding_text_case)
        this.findingRegexView = findViewById(R.id.finding_regex)
        this.findingPrevView = findViewById(R.id.finding_prev)
        this.findingNextView = findViewById(R.id.finding_next)
        this.replacingRootView = findViewById(R.id.replacing_root)
        this.replacingInputView = findViewById(R.id.replacing_input)
        this.replacingCurrentView = findViewById(R.id.replacing_current)
        this.replacingAllView = findViewById(R.id.replacing_all)

        findControlBac1 = ContextCompat.getDrawable(context, R.drawable.bac_find_control)
        findControlBac2 = ContextCompat.getDrawable(context, R.drawable.bac_find_control2)

        // 监听搜索输入改变
        findingInputView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                presentation?.onSearchTextChange(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
        // 搜索状态改变
        findingCaseView.setOnClickListener {
            ignoreCase = !ignoreCase
            if (ignoreCase) {
                it.setForeground(findControlBac1)
            } else {
                it.setForeground(findControlBac2)
            }
            presentation?.switchTextCase(ignoreCase)
        }
        findingRegexView.setOnClickListener {
            useRegex = !useRegex
            if (useRegex) {
                it.setForeground(findControlBac1)
            } else {
                it.setForeground(findControlBac2)
            }
            presentation?.switchRegex(useRegex)
        }
        // 查找
        findingPrevView.setOnClickListener {
            presentation?.searchPrevious()
        }
        findingNextView.setOnClickListener {
            presentation?.searchNext()
        }
        // 替换
        replacingCurrentView.setOnClickListener {
            presentation?.replaceCurrent(replacingInputView.text.toString())
        }
        replacingAllView.setOnClickListener {
            presentation?.replaceAll(replacingInputView.text.toString())
        }
    }

    fun hideReplacementPart() {
        replacingRootView.visibility = View.GONE
    }

    fun showReplacementPart() {
        replacingRootView.visibility = View.VISIBLE
    }

    fun isReplacementPartShowing(): Boolean = replacingRootView.visibility == VISIBLE

    fun getSearchText(): String {
        return findingInputView.text.toString()
    }

    fun getReplacementText(): String {
        return replacingInputView.text.toString()
    }

    fun setFindingPresentation(presentation: FindingPresentation?) {
        this.presentation = presentation
    }

    interface FindingPresentation {
        fun switchTextCase(ignoreCase: Boolean)
        fun switchRegex(useRegex: Boolean)
        fun onSearchTextChange(text: String)
        fun searchPrevious()
        fun searchNext()
        fun replaceCurrent(replacement: String)
        fun replaceAll(replacement: String)
    }
}
