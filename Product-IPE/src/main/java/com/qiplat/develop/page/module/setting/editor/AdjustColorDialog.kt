package com.qiplat.develop.page.module.setting.editor

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.fragment.app.FragmentActivity
import com.qiplat.develop.R
import com.rapid.android.ui.widget.dialog.CenterPopupDialog
import com.rapid.android.ui.widget.editor.QiCodeEditor
import com.qiplat.open.ui.widget.input.QiActionIconInputField
import com.rapid.android.ui.widget.dialog.ColorPickerDialog
import com.rapid.api.Platform
import com.rapid.api.component.widget.editor.EditorTheme
import com.rapid.api.component.widget.editor.SampleCode
import com.rapid.api.framework.project.ProjectServiceKeys
import com.rapid.api.kotlin.project.getService
import com.rapid.api.lang.factory.LanguageFactory
import com.rapid.api.project.service.LanguageManager

class AdjustColorDialog(val context: Context) : CenterPopupDialog(context) {
    private val inputField: QiActionIconInputField
    private val colorView: View
    private val codeEditor: QiCodeEditor
    private var colorChangeCallback: (color: Int) -> Unit = {}
    private var confirmCallback: () -> Unit = {}
    private var cancelCallback: () -> Unit = {}

    init {
        val view = View.inflate(context, R.layout.dialog_editor_color_adjust, null)
        this.inputField = view.findViewById(R.id.editor_color_adjust_input)
        this.colorView = view.findViewById(R.id.editor_color_adjust_drawable)
        this.codeEditor = view.findViewById(R.id.editor_color_adjust_sample)
        codeEditor.editable = false

        inputField.setIconClickListener {
            val dialog = ColorPickerDialog(context)
            dialog.setTitle(R.string.dialog_button_input_color_extra)
            dialog.setConfirmButtonText(R.string.dialog_button_ok)
            dialog.setOnColorPickListener(object : ColorPickerDialog.OnColorPickListener {
                override fun onPickColor(colorInt: Int, colorHex: String, colorString: String) {
                    setColor(colorInt)
                    colorChangeCallback.invoke(colorInt)
                }
            })
            dialog.show()
        }
        setContent(view)
        setCancelable(false)
        setConfirmClickListener {
            dismiss()
            confirmCallback.invoke()
        }
        setCancelClickListener {
            dismiss()
            cancelCallback.invoke()
        }
    }

    @OptIn(ExperimentalStdlibApi::class)
    fun setColor(color: Int) {
        colorView.background = ColorDrawable(color)
        inputField.setText("#" + color.toHexString().uppercase())
    }

    fun getColor(): Int {
        return Color.parseColor(inputField.getText())
    }

    fun loadSampleCode(sampleCode: SampleCode?) {
        sampleCode ?: return
        codeEditor.setText(sampleCode.text)
        codeEditor.language = TempThemeLanguage(sampleCode)
    }

    fun loadTheme(theme: EditorTheme) {
        codeEditor.setTheme(theme)
    }

    fun setColorChangeCallback(callback: (color: Int) -> Unit) {
        this.colorChangeCallback = callback
    }

    fun setConfirmCallback(callback: () -> Unit) {
        this.confirmCallback = callback
    }

    fun setCancelCallback(callback: () -> Unit) {
        this.cancelCallback = callback
    }

    fun callAddTextChangedListener() {
        inputField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (s?.length == 9){
                    val colorInt = getColor()
                    colorView.background = ColorDrawable(colorInt)
                    colorChangeCallback.invoke(colorInt)
                }
            }
        })
    }

    private fun findLanguageFactory(languageId: String): LanguageFactory? {
        Platform.getProjectFramework().managers.forEach {
            it.getService(LanguageManager::class)?.apply {
                val factory = findLanguageFactory(languageId)
                if (factory != null) {
                    return factory
                }
            }
        }
        var result: LanguageFactory? = null
        Platform.withService(ProjectServiceKeys.LANGUAGE) {
            result = it.findLanguageFactory(languageId)
        }
        return result
    }

    companion object {
        @JvmStatic
        fun checkColor(color: String): Boolean {
            return color.startsWith("#") && (color.length == 7 || color.length == 9)
        }
    }
}