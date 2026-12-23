package com.qiplat.develop.framework.domain.editor

import android.app.Activity
import android.widget.Toast
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog
import com.rapid.android.ui.widget.editor.QiCodeEditor
import com.qiplat.develop.framework.domain.editor.location.LocationContentProvider
import com.qiplat.develop.framework.domain.editor.location.LocationDisplayDialog
import com.rapid.api.Platform
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.component.widget.window.Window
import com.rapid.api.ext.file.VirtualFileReader
import com.rapid.api.framework.domain.DomainDataKeys
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.ProjectServiceKeys
import com.rapid.api.kotlin.withService
import com.rapid.api.lang.engine.action.CodeAction
import com.rapid.api.lang.engine.baseModel.WorkspaceEdit
import com.rapid.framework.data.document.Location
import com.rapid.framework.vfs.VirtualFile

fun showCodeActions(
    activity: Activity,
    actions: List<CodeAction>?,
    title: String,
    block: () -> Unit
) {
    if (actions.isNullOrEmpty()) {
        return
    }
    activity.runOnUiThread {
        val dialog = QiBottomListDialog.make(activity)
        dialog.setTitle(title)
        dialog.setContentItems(actions, { item -> item.title }) { parent, view, position, id ->
            dialog.dismiss()
            val codeAction: CodeAction = actions[position]
            val workspaceEdit: WorkspaceEdit = codeAction.workspaceEdit
            doWorkspaceEdit(activity, workspaceEdit)
            if (codeAction.work != null) {
                codeAction.work.run()
            }
        }
        block()
    }
}

fun doWorkspaceEdit(activity: Activity, edit: WorkspaceEdit?) {
    if (edit == null) {
        return
    }
    activity.runOnUiThread {
        for ((key, value) in edit.changes) {
            val windowContainer = Platform.getData(DomainDataKeys.WINDOWS)
            val window: Window =
                windowContainer.openWindow(key)
            if (window is Editor) {
                window.doTextEdits(value)
            }
        }
    }
}

fun showLocations(activity: Activity, tipResId: Int, titleResId: Int, locations: MutableList<Location>?) {
    showLocations(activity, activity.getString(tipResId), activity.getString(titleResId), locations)
}

fun showLocations(activity: Activity, emptyTip: String, title: String, locations: MutableList<Location>?) {
    if (locations.isNullOrEmpty()) {
        activity.runOnUiThread {
            Toast.makeText(activity, emptyTip, Toast.LENGTH_SHORT).show()
        }
        return
    }
    activity.runOnUiThread {
        if (locations.size == 1) {
            navigateToWindow(locations.firstOrNull())
        } else {
            val dialog = LocationDisplayDialog(activity)
            dialog.setLocationContentProvider(object : LocationContentProvider {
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
            dialog.setOnLocationPerformListener {
                navigateToWindow(it)
                dialog.dismiss()
            }
            dialog.setLocations(locations)
            dialog.show()
        }
    }
}

fun navigateToWindow(location: Location?) {
    location ?: return
    val window = Platform.getData(DomainDataKeys.WINDOWS).openWindow(location.virtualFile)
    if (window is Editor) {
        location.range.start.apply {
            window.gotoPosition(line, character)
        }
    }
}