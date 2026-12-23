package com.qiplat.develop.framework.domain.editor

import android.graphics.drawable.Drawable
import com.qiplat.develop.R
import com.qiplat.develop.framework.project.lang.LanguageEngineDriver
import com.rapid.api.Platform
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.icon.IconService
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction
import com.rapid.api.framework.project.ProjectDataKeys
import com.rapid.api.project.service.LanguageManager

class CodeGenerateMenuAction: BaseEditorMenuAction() {

    override fun getId(): String = ID_SOURCE_ACTION

    override fun getTitle(): String = Platform.getApplicationContext().getString(R.string.menu_editor_code_source)

    override fun getIcon(): Drawable {
        val provider = Platform.getService(CommonServiceKeys.ICON)
        val icon = provider.getIcon(IconService.EDITOR_ACTION_SOURCE)
        return icon.getDrawable()
    }

    override fun isEnabled(arg: Editor): Boolean {
        val projectManager = Platform.getData(ProjectDataKeys.PROJECT_MANAGER)
        return projectManager.getService(LanguageManager::class.java)
            ?.getEngine(arg.language)
            ?.sourceGenerating != null
    }

    override fun perform(arg: Editor) {
        LanguageEngineDriver.getInstance().requestSourceGenerating(arg) {
            showCodeActions(activity, it, "生成代码") {
                arg.hideSoftInput()
            }
        }
    }
}