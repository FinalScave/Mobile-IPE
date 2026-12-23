package com.qiplat.develop.framework.domain.editor

import android.graphics.drawable.Drawable
import com.qiplat.develop.R
import com.qiplat.develop.framework.project.lang.LanguageEngineDriver
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.icon.IconService
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction
import com.rapid.api.framework.project.ProjectServiceKeys

class GotoImplementationsMenuAction : BaseEditorMenuAction() {

    override fun getId(): String = ID_GOTO_IMPLEMENTATIONS

    override fun getTitle(): String =
        applicationContext.getString(R.string.menu_editor_code_implementation)

    override fun getIcon(): Drawable {
        val provider = getService(CommonServiceKeys.ICON)
        val icon = provider.getIcon(IconService.EDITOR_ACTION_GOTO_IMPLEMENTATION)
        return icon.getDrawable()
    }

    override fun perform(arg: Editor) {
        LanguageEngineDriver.getInstance().requestImplementations(arg) {
            it ?: return@requestImplementations
            showLocations(
                activity,
                R.string.tip_implementation_find_empty,
                R.string.dialog_title_found_implementation,
                it
            )
        }
    }

    override fun isEnabled(arg: Editor): Boolean {
        val languageManager = getService(ProjectServiceKeys.LANGUAGE)
        return languageManager.getEngine(arg.language)?.implementation != null
    }
}