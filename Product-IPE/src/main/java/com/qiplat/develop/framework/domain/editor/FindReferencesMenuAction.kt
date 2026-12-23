package com.qiplat.develop.framework.domain.editor

import android.graphics.drawable.Drawable
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.icon.IconService
import com.qiplat.develop.R
import com.qiplat.develop.framework.project.lang.LanguageEngineDriver
import com.rapid.api.framework.project.ProjectServiceKeys

class FindReferencesMenuAction: BaseEditorMenuAction() {

    override fun getId(): String = ID_FIND_REFERENCES

    override fun getTitle(): String = applicationContext.getString(R.string.menu_editor_code_reference)

    override fun getIcon(): Drawable {
        val provider = getService(CommonServiceKeys.ICON)
        val icon = provider.getIcon(IconService.EDITOR_ACTION_FIND_REFERENCE)
        return icon.getDrawable()
    }

    override fun perform(arg: Editor) {
        LanguageEngineDriver.getInstance().requestReferences(arg) {
            showLocations(
                activity,
                R.string.tip_reference_find_empty,
                R.string.dialog_title_found_references,
                it
            )
        }
    }

    override fun isEnabled(arg: Editor): Boolean {
        val languageManager = getService(ProjectServiceKeys.LANGUAGE)
        return languageManager.getEngine(arg.language)?.reference != null
    }
}