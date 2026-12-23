package cn.tiecode.foundation.menu.editor

import android.graphics.drawable.Drawable
import android.widget.Toast
import cn.tiecode.R
import cn.tiecode.foundation.menu.editor.action.AddEventOrMethodAction
import cn.tiecode.foundation.menu.editor.action.CodeAction.CheckActionCallback
import cn.tiecode.foundation.project.TiecodeProjectManager
import cn.tiecode.foundation.util.ContextLocal
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction
import com.rapid.util.android.ContextUtils

class AddEventMenuAction : BaseEditorMenuAction() {
    private val addEventOrMethodAction = AddEventOrMethodAction()

    override fun isEnabled(arg: Editor?): Boolean {
        if (arg == null || !arg.name.endsWith(".t")) {
            return false
        }
        val projectManager = projectFramework.activeManager
        return (projectManager is TiecodeProjectManager)
    }
    override fun perform(arg: Editor) {
        performAddEvent(arg)
    }

    override fun getId(): String = "addEvent"

    override fun getTitle(): String = "添加事件/方法"

    override fun getIcon(): Drawable? {
        val context = ContextLocal.currentContext()
        return ContextUtils.getDrawable(context, R.drawable.ic_menu_tiecode_event_add)
    }

    private fun performAddEvent(editor: Editor) {
        val position = editor.cursorPosition
        addEventOrMethodAction.checkAction(
            editor.virtualFile,
            position.line,
            position.character,
            object : CheckActionCallback {
                override fun onHasAction() {
                    addEventOrMethodAction.perform(editor)
                }

                override fun onNoAction(msg: String?) {
                    Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
                }
            })
    }
}