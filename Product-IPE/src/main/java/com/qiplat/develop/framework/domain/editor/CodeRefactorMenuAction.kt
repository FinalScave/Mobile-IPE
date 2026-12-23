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

class CodeRefactorMenuAction: BaseEditorMenuAction() {

    override fun getId(): String = ID_CODE_REFACTOR

    override fun getTitle(): String = applicationContext.getString(R.string.menu_editor_code_refactor)

    override fun getIcon(): Drawable {
        val provider = getService(CommonServiceKeys.ICON)
        val icon = provider.getIcon(IconService.EDITOR_ACTION_REFACTOR)
        return icon.getDrawable()
    }

    override fun isEnabled(arg: Editor): Boolean {
        val languageManager = getService(ProjectServiceKeys.LANGUAGE)
        return languageManager.getEngine(arg.language)?.refactor != null
    }

    override fun perform(arg: Editor) {
        LanguageEngineDriver.getInstance().requestRefactor(arg) {
            showCodeActions(activity, it, "重构") {
                arg.hideSoftInput()
            }
        }
    }
}