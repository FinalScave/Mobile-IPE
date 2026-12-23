package com.qiplat.develop.framework.domain.editor

import android.graphics.drawable.Drawable
import android.widget.Toast
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.lang.engine.symbol.SymbolInfo
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.icon.IconService
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog
import com.rapid.android.ui.widget.editor.QiCodeEditor
import com.qiplat.develop.framework.domain.editor.location.LocationContentProvider
import com.qiplat.develop.framework.project.lang.LanguageEngineDriver
import com.qiplat.develop.framework.domain.editor.symbol.SymbolsDisplayDialog
import com.rapid.api.ext.file.VirtualFileReader
import com.rapid.api.framework.project.ProjectServiceKeys
import com.rapid.api.kotlin.withService
import com.rapid.framework.annotation.Desc
import com.rapid.framework.data.document.Location
import com.rapid.framework.vfs.VirtualFile

class FindSymbolsMenuAction : BaseEditorMenuAction() {

    override fun getId(): String = ID_SYMBOL

    override fun getTitle(): String = applicationContext.getString(R.string.menu_editor_code_index)

    override fun getIcon(): Drawable {
        val provider = getService(CommonServiceKeys.ICON)
        val icon = provider.getIcon(IconService.EDITOR_ACTION_INDEX)
        return icon.getDrawable()
    }

    override fun perform(arg: Editor) {
        val dialog = QiBottomTextInputDialog.make(activity)
        dialog.setTitle(R.string.dialog_title_symbol_index)
        dialog.setInputTitle(R.string.dialog_content_symbol_index)
        dialog.setPositiveButton(R.string.text_ok) {
            val text = dialog.getText()
            if (text == "") {
                Toast.makeText(activity, R.string.tip_symbol_input_empty, Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }
            LanguageEngineDriver.getInstance().findSymbols(text) {
                showSymbolsDialog(it)
            }
            dialog.dismiss()
        }
    }

    override fun isEnabled(arg: Editor): Boolean {
        val languageManager = getService(ProjectServiceKeys.LANGUAGE)
        return languageManager.getEngine(arg.language)?.symbol != null
    }

    private fun showSymbolsDialog(
        symbols: MutableMap<@Desc(value = "LanguageId") String, MutableList<SymbolInfo>>
    ) {
        runUI {
            if (symbols.isEmpty()) {
                Toast.makeText(
                    activity,
                    R.string.tip_symbol_find_empty,
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val displayWindow = SymbolsDisplayDialog(activity)
                displayWindow.setLocationContentProvider(object : LocationContentProvider {
                    private var virtualFile: VirtualFile? = null

                    override fun provideText(location: Location): String {
                        this.virtualFile = location.virtualFile
                        return VirtualFileReader.readString(virtualFile)
                    }

                    override fun provideHighlight(codeEditor: QiCodeEditor) {
                        withService(DomainServiceKeys.EDITOR_THEME) {
                            codeEditor.setTheme(theme)
                        }
                        withService(ProjectServiceKeys.LANGUAGE) {
                            findLanguageFactory(virtualFile?.extension)?.let {
                                codeEditor.language = it.newLanguage()
                            }
                        }
                    }
                })
                displayWindow.setOnLocationPerformListener {
                    navigateToWindow(it)
                    displayWindow.dismiss()
                }
                displayWindow.setSymbols(symbols)
                displayWindow.show()
            }
        }
    }
}