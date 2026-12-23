package cn.tiecode.android.project.file

import android.widget.Toast
import com.rapid.api.project.structure.extension.PSObjectCreationOption
import com.rapid.api.project.structure.extension.PSObjectCreationOption.OnCreatePSObjectListener
import com.rapid.api.project.structure.PSCheckedNewChildObject
import com.rapid.api.project.structure.PSFile
import com.rapid.util.file.FileUtils
import com.rapid.api.Platform
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.project.structure.extension.PSObjectCreationForm
import com.rapid.api.project.structure.extension.PSObjectCreationOption.KEY_FILENAME
import com.rapid.framework.data.form.Form
import com.rapid.framework.data.form.FormInput
import com.rapid.framework.data.replacement.ReplaceableText
import java.io.File

/**
 * 新建结绳窗口类操作
 *
 * @author Scave
 */
class WindowClassCreationOption : BaseObject(), PSObjectCreationOption {

    override fun getName(): String {
        return "新建窗口类"
    }

    override fun getForm(): Form {
        return Form().apply {
            addInput(
                FormInput(
                    KEY_FILENAME,
                    "类名",
                    "请输入窗口类名"
                )
            )
        }
    }

    override fun create(
        parent: PSCheckedNewChildObject,
        form: Form,
        listener: OnCreatePSObjectListener
    ) {
        if (parent !is PSFile) {
            return
        }
        val path = parent.file.path
        val activity = Platform.getActivity() ?: return
        var className = PSObjectCreationForm.getFileName(form)
        if (className.trim { it <= ' ' }.isEmpty()) {
            Toast.makeText(activity, "名称不能为空", Toast.LENGTH_SHORT).show()
            return
        }
        if (!Character.isJavaIdentifierStart(className[0])) {
            Toast.makeText(activity, "名称必须为合法标识符", Toast.LENGTH_SHORT).show()
            return
        }
        if (className.endsWith(".t")) {
            className = className.substring(0, className.length - 2)
        }
        val file = File(path, "$className.t")
        if (file.exists()) {
            listener.onFail("文件已存在")
            return
        }
        if (!file.createNewFile()) {
            listener.onFail("创建失败")
            return
        }
        writeInitText(file, className)
        listener.onSuccess(PSFile(file))
    }

    private fun writeInitText(file: File, name: String) {
        val code = ReplaceableText.fromAsset(applicationContext, "templates/file/android/窗口.t")
            .addReplaceContent("\${类名}", name)
            .replace()
        FileUtils.writeFile(code, file)
    }
}