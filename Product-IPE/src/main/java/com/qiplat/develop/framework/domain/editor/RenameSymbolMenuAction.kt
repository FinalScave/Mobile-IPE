package com.qiplat.develop.framework.domain.editor

import android.graphics.drawable.Drawable
import android.view.View
import android.widget.Toast
import com.qiplat.develop.R
import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog
import com.qiplat.develop.framework.project.lang.LanguageEngineDriver
import com.qiplat.develop.framework.project.lang.LanguageEngineDriver.RequestCallback
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.ext.file.VirtualFileWriter
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.icon.IconService
import com.rapid.api.framework.domain.DomainDataKeys
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction
import com.rapid.api.framework.project.ProjectServiceKeys
import com.rapid.api.lang.engine.baseModel.TextEdit
import com.rapid.api.lang.engine.baseModel.WorkspaceEdit
import com.rapid.framework.BackgroundTask
import com.rapid.framework.vfs.VirtualFile
import io.github.rosemoe.sora.util.TextEditUtils
import io.github.rosemoe.sora.widget.CodeEditor

class RenameSymbolMenuAction : BaseEditorMenuAction(), RequestCallback<WorkspaceEdit> {

    override fun getId(): String = ID_RENAME

    override fun getTitle(): String = applicationContext.getString(R.string.menu_editor_code_rename)

    override fun getIcon(): Drawable {
        val provider = getService(CommonServiceKeys.ICON)
        val icon = provider.getIcon(IconService.EDITOR_ACTION_RENAME)
        return icon.getDrawable()
    }

    override fun perform(arg: Editor) {
        val driver = LanguageEngineDriver.getInstance()
        driver.prepareRename(arg) { renameProvider, detail ->
            detail ?: return@prepareRename
            val dialog = QiBottomTextInputDialog.make(activity)
            dialog.setTitle(R.string.dialog_title_rename)
            dialog.setInputTitle(detail.placeholder)
            dialog.setPositiveButton(R.string.dialog_button_ok, View.OnClickListener {
                val text = dialog.getText().trim()
                if (text.isEmpty() || !renameProvider.isValidName(text)) {
                    Toast.makeText(activity, R.string.tip_name_input_invalid, Toast.LENGTH_SHORT)
                        .show()
                    return@OnClickListener
                }
                driver.requestRename(arg, detail, text, this)
                dialog.dismiss()
            })
        }
    }

    override fun isEnabled(arg: Editor): Boolean {
        val languageManager = getService(ProjectServiceKeys.LANGUAGE)
        return languageManager.getEngine(arg.language)?.rename != null
    }

    override fun onResult(result: WorkspaceEdit?) {
        result ?: return
        val windows = getData(DomainDataKeys.WINDOWS)
        result.changes.forEach { entry ->
            val openedWindow = windows.findWindow(entry.key)
            if (openedWindow != null && openedWindow is CodeEditor) {
                TextEditUtils.performTextEdits(openedWindow, entry.value)
            } else {
                renameUnopenedFile(entry.key, entry.value)
            }
        }
    }

    private fun renameUnopenedFile(file: VirtualFile, edits: List<TextEdit>) {
        BackgroundTask.getInstance().execute {
            val document = DocumentEditUtils.makeDocument(file)
            DocumentEditUtils.performTextEdits(document, edits)
            if (!VirtualFileWriter.writeFileString(file, document.toString())) {
                runUI {
                    Toast.makeText(
                        activity,
                        applicationContext.getString(R.string.tip_rename_infile_failed, file.name),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}