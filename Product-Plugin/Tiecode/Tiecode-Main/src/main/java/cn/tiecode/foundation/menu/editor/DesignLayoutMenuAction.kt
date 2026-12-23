package cn.tiecode.foundation.menu.editor

import android.graphics.drawable.Drawable
import android.widget.Toast
import cn.tiecode.R
import cn.tiecode.compiler.component.TCTargetPlatform
import cn.tiecode.foundation.menu.editor.action.CodeAction.CheckActionCallback
import cn.tiecode.foundation.menu.editor.action.EditLayoutAction
import cn.tiecode.foundation.project.TiecodeProject
import cn.tiecode.foundation.project.TiecodeProjectManager
import cn.tiecode.foundation.util.ContextLocal
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog
import com.rapid.util.android.ContextUtils

class DesignLayoutMenuAction : BaseEditorMenuAction() {
    companion object {
        @JvmStatic
        private val DESIGN_OPTIONS = arrayOf("使用TLY编辑", "可视化设计布局")
    }

    override fun getId(): String = "designLayout"

    override fun getTitle(): String = "设计布局"

    override fun getIcon(): Drawable? {
        val context = ContextLocal.currentContext()
        return ContextUtils.getDrawable(context, R.drawable.ic_menu_tiecode_layout_design)
    }

    override fun isEnabled(arg: Editor?): Boolean {
        if (arg == null || !arg.name.endsWith(".t")) {
            return false
        }
        val projectManager = projectFramework.activeManager
        return (projectManager is TiecodeProjectManager)
    }

    override fun perform(arg: Editor) {
        val project = project as TiecodeProject
        if (project.platform == TCTargetPlatform.ANDROID || project.platform == TCTargetPlatform.HTML) {
            val editLayoutAction = EditLayoutAction()
            arg.hideSoftInput()
            performDesignLayout(editLayoutAction, arg)
        } else {
            Toast.makeText(activity, "当前工程不支持设计布局", Toast.LENGTH_SHORT).show()
        }
    }

    private fun performDesignLayout(editLayoutAction: EditLayoutAction, editor: Editor) {
        val dialog = QiBottomListDialog.make(activity)
        dialog.setTitle("选择方式")
        dialog.setContentItems(DESIGN_OPTIONS) { _, _, position, _ ->
            if (position == 0) {
                editLayoutAction.setMode(EditLayoutAction.MODE_EDIT)
                editLayout(editLayoutAction, editor)
            } else {
                editLayoutAction.setMode(EditLayoutAction.MODE_DESIGN)
                editLayout(editLayoutAction, editor)
            }
            dialog.dismiss()
        }
    }

    private fun editLayout(editLayoutAction: EditLayoutAction, editor: Editor) {
        val position = editor.cursorPosition
        editLayoutAction.checkAction(
            editor.virtualFile,
            position.line,
            position.character,
            object : CheckActionCallback {
                override fun onHasAction() {
                    editLayoutAction.perform(editor)
                }

                override fun onNoAction(msg: String?) {
                    val msg = if ((project as TiecodeProject).platform == TCTargetPlatform.ANDROID) {
                        "只有在窗口/组件容器/自定义组件中能设计布局"
                    } else {
                        "只有在网页中能设计布局"
                    }
                    Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
                }
            })
    }
}