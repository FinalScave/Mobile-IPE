package cn.tiecode.foundation.menu.editor.action

import android.content.Context
import android.widget.Toast
import androidx.annotation.IntDef
import cn.tiecode.compiler.ide.TCCodeActionResult
import cn.tiecode.foundation.lang.tie.TCConvertUtil
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog
import com.rapid.api.component.widget.editor.Editor
import io.github.rosemoe.sora.util.TextEditUtils
import io.github.rosemoe.sora.widget.CodeEditor

/**
 * 添加事件或者虚拟方法的对话框
 * @param targetName 变量名称
 * @author Scave
 */
class AddEventOrMethodDialog @JvmOverloads constructor(
    context: Context,
    private val codeActionResult: TCCodeActionResult
) : QiBottomListDialog(context) {
    companion object {
        const val TYPE_EVENT = 1
        const val TYPE_VIRTUAL_METHOD = 1 shl 1
        const val TYPE_ALL = TYPE_EVENT or TYPE_VIRTUAL_METHOD
    }
    @IntDef(value = [TYPE_EVENT, TYPE_VIRTUAL_METHOD], flag = true)
    @Target(AnnotationTarget.FIELD, AnnotationTarget.PROPERTY)
    annotation class AddType

    init {
        setTitle("选择事件/方法")
    }

    fun showForUser(editor: Editor) {
        setContentItems(codeActionResult.actions, { it.title }, { _, _, position, _ ->
            dismiss()
            try {
                val rapidTextEdits = TCConvertUtil.convertAsRapidTextEdits(codeActionResult.actions[position].edits)
                TextEditUtils.performTextEdits(editor as CodeEditor, rapidTextEdits)
            } catch (_: Exception) {
                Toast.makeText(context, "添加失败", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
