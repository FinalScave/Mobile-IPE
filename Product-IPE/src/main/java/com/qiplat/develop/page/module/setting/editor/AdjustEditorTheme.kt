package com.qiplat.develop.page.module.setting.editor

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ExpandableListView
import android.widget.Toast
import com.qiplat.develop.R
import com.qiplat.develop.framework.PrivatePath
import com.rapid.android.ui.app.RapidBackActivity
import com.qiplat.open.ui.widget.input.QiActionIconInputField
import com.qiplat.open.ui.widget.input.QiProgressInputField
import com.qiplat.open.ui.widget.input.QiTextInputField
import com.qiplat.develop.page.module.file.FileSelect
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.android.ui.widget.dialog.ColorPickerDialog
import com.rapid.android.ui.widget.setting.TextArrowItemView
import com.rapid.api.component.widget.editor.EditorAppearance
import com.rapid.api.component.widget.editor.EditorTheme
import com.rapid.api.ext.app.PageNames
import com.rapid.api.ext.file.FileSuffixes
import com.rapid.api.ext.file.PublicPath
import com.rapid.api.framework.common.intent.IntentKeys
import java.io.File
import java.io.IOException
import java.lang.Exception

class AdjustEditorTheme() : RapidBackActivity() {
    companion object {
        const val IS_MODIFY_MODE = "IS_MODIFY_MODE"
        const val REQUEST_SELECT_FONT = 2
    }

    private var isModifyMode = false
    private lateinit var adapter: EditorColorConfigAdapter
    private lateinit var editorTheme: EditorTheme
    private lateinit var editorAppearance: EditorAppearance
    private lateinit var fontSettingView: TextArrowItemView
    private lateinit var lineSpacingSettingView: TextArrowItemView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent?.let {
            isModifyMode = it.getBooleanExtra(IS_MODIFY_MODE, false)
        }
        this.initialize(R.layout.activity_editor_adjust, getString(R.string.title_editor_theme)) {
            onBackPressed()
        }
    }

    override fun initViews() {
        this.editorTheme = editorThemeService.theme
        this.editorAppearance = editorTheme.appearance.copy()

        this.adapter =
            EditorColorConfigAdapter(
                this,
                editorTheme
            )
        findViewById<ExpandableListView>(R.id.editor_setting_list).let {
            it.setAdapter(adapter)
            it.setOnChildClickListener { _, _, groupPosition, childPosition, _ ->
                if (groupPosition == 0) {
                    showBottomInputDialog(groupPosition, childPosition)
                } else {
                    showPreviewDialog(groupPosition, childPosition)
                }
                return@setOnChildClickListener true
            }
        }

        this.fontSettingView = findViewById(R.id.editor_setting_font)
        fontSettingView.apply {
            editorAppearance.fontName?.let {
                description = it
            }
            setClick {
                Intent(this@AdjustEditorTheme, FileSelect::class.java).let {
                    it.putExtra(IntentKeys.FILE_SELECTION_FILTER_SUFFIX, FileSuffixes.FONTS)
                    startActivityForResult(it, REQUEST_SELECT_FONT)
                }
            }
        }

        this.lineSpacingSettingView = findViewById(R.id.editor_setting_linespacing)
        lineSpacingSettingView.apply {
            defaultText = editorAppearance.lineSpacing.toString()
            setClick {
                showLineSpacingDialog()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_SELECT_FONT && resultCode == RESULT_OK) {
            if (data == null) {
                fontSettingView.description = getString(R.string.text_default_font)
                editorAppearance.fontPath = null
            } else {
                data.getStringExtra(IntentKeys.FILE_SELECTION_RESULT)?.let {
                    try {
                        editorAppearance.fontPath = it
                        fontSettingView.description = it
                    } catch (_: IOException) { }
                }
            }
        }
    }

    private fun showLineSpacingDialog() {
        val dialog = QiBottomDialog.make(this).setTitle(R.string.dialog_title_input_linespacing)
        val inputView =
            QiProgressInputField(this)
        inputView.setMaxProgress(20)
        inputView.scale = 10f
        inputView.setValueMode(QiProgressInputField.MODE_FLOAT)
        inputView.setProgress((editorAppearance.lineSpacing * 10).toInt())
        inputView.title = getString(R.string.dialog_title_input_linespacing)
        inputView.hint = getString(R.string.dialog_content_input_linespacing)
        dialog.setContentView(inputView)
        dialog.setPositiveButton(R.string.text_ok) {
            val progress = inputView.progress
            editorAppearance.lineSpacing = progress
            lineSpacingSettingView.defaultText = progress.toString()
            dialog.dismiss()
        }
    }

    private fun showPreviewDialog(groupPosition: Int, childPosition: Int) {
        val group = adapter.getGroup(groupPosition)
        val configItem = adapter.getChild(groupPosition, childPosition)
        val initColor = configItem.color
        val popupDialog = AdjustColorDialog(this)
        popupDialog.setColor(configItem.color)
        popupDialog.loadSampleCode(group.getSampleCode(editorTheme))
        popupDialog.show()
        val tempTheme = TempEditorTheme(editorAppearance, adapter.modifiedConfigs)
        popupDialog.loadTheme(tempTheme)
        popupDialog.setColorChangeCallback {
            configItem.color = it
            popupDialog.loadTheme(tempTheme)
        }
        popupDialog.setConfirmCallback {
            adapter.notifyDataSetChanged()
        }
        popupDialog.setCancelCallback {
            configItem.color = initColor
        }
        popupDialog.callAddTextChangedListener()
    }

    @OptIn(ExperimentalStdlibApi::class)
    private fun showBottomInputDialog(groupPosition: Int, childPosition: Int) {
        val configItem = adapter.getChild(groupPosition, childPosition)
        val dialog = QiBottomDialog.make(this).setTitle(R.string.dialog_title_input_color)
        val inputView = QiActionIconInputField(this)
        inputView.setTitle(getString(R.string.dialog_content_input_color))
        inputView.setHint(getString(R.string.dialog_hint_input_color))
        inputView.setActionIcon(R.drawable.ic_domain_menu_color)
        if (configItem.color != 0) {
            inputView.setText("#" + configItem.color.toHexString().uppercase())
        }
        inputView.setIconClickListener {
            dialog.dismiss()
            val pickerDialog = ColorPickerDialog(this)
            pickerDialog.setTitle(R.string.dialog_button_input_color_extra)
            pickerDialog.setConfirmButtonText(R.string.dialog_button_ok)
            pickerDialog.setOnColorPickListener(object : ColorPickerDialog.OnColorPickListener {
                override fun onPickColor(colorInt: Int, colorHex: String, colorString: String) {
                    val configItem = adapter.getChild(groupPosition, childPosition)
                    configItem.color = colorInt
                    adapter.notifyDataSetChanged()
                }
            })
            pickerDialog.show()
        }
        dialog.setContentView(inputView)
        dialog.setPositiveButton(R.string.text_ok) {
            val text = inputView.getText()
            if (!AdjustColorDialog.checkColor(text)) {
                Toast.makeText(this, R.string.tip_color_format_error, Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }
            configItem.color = Color.parseColor(text)
            adapter.notifyDataSetChanged()
            dialog.dismiss()
        }
    }

    @SuppressWarnings("all")
    override fun onBackPressed() {
        if (isModifyMode) {
            val dialog = QiBottomDialog.make(this).setTitle(R.string.text_tip)
            dialog.setContent(R.string.dialog_content_color_save)
            dialog.setPositiveButton(R.string.dialog_button_color_save_ok) {
                try {
                    editorTheme.loadAppearance(editorAppearance)
                } catch (_: Exception) { }
                editorTheme.loadColorConfigs(adapter.modifiedConfigs)
                editorTheme.save()
                dialog.dismiss()
                mFinish()
            }
            dialog.setNegativeButton(R.string.dialog_button_color_save_exit) {
                dialog.dismiss()
                mFinish()
            }
        } else {
            val dialog = QiBottomDialog.make(this).setTitle(R.string.dialog_title_input_theme)
            val inputView = QiTextInputField(this)
            inputView.setTitle(getString(R.string.dialog_content_input_theme))
            inputView.setHint(getString(R.string.dialog_hint_input_theme))
            dialog.setContentView(inputView)
            dialog.setCancelable(false)
            dialog.setPositiveButton(R.string.text_ok) {
                val text = inputView.getText()
                if ("" == text) {
                    Toast.makeText(this, R.string.tip_input_theme_empty, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val newPath =
                    systemPath.getPrivatePath(PrivatePath.EDITOR_THEMES) + File.separator + inputView.getText()
                val newThemeDir = File(newPath)
                val newEditorTheme = editorTheme.copy(newThemeDir)
                try {
                    editorTheme.loadAppearance(editorAppearance)
                } catch (_: Exception) { }
                newEditorTheme.loadColorConfigs(adapter.modifiedConfigs)
                newEditorTheme.save()
                editorThemeService.addTheme(newEditorTheme)
                dialog.dismiss()
                mFinish()
                setResult(Activity.RESULT_OK)
            }
            dialog.setNegativeButton(R.string.dialog_button_color_save_exit) {
                dialog.dismiss()
                mFinish()
            }
        }
    }
}