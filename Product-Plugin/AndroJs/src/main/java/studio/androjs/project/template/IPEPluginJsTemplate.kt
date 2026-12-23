package studio.androjs.project.template

import android.graphics.drawable.Drawable
import com.rapid.api.project.BaseTemplate
import com.rapid.api.project.Project
import com.rapid.framework.data.form.Form
import com.rapid.framework.data.form.FormInput
import com.rapid.framework.data.replacement.ReplaceableText
import com.rapid.util.android.AssetUtils
import studio.androjs.project.AndroJsProject
import studio.androjs.util.ContextLocal
import java.io.File

class IPEPluginJsTemplate : BaseTemplate<AndroJsProject>() {
    companion object {
        const val KEY_ID = "id"
        const val KEY_DESC = "desc"
        const val KEY_AUTHOR = "desc"
    }

    override fun getName(): String = "结绳JS插件"

    override fun getPicture(): Drawable? = null

    override fun getDefaultProjectName(): String = "我的插件"

    override fun getForm(): Form {
        return Form().apply {
            addInput(
                FormInput(FormInput.Kind.STRING, KEY_ID, "插件ID", "插件的ID，如 js.plugin1")
            )
            addInput(
                FormInput(FormInput.Kind.STRING, KEY_DESC, "插件描述", "插件的用途描述")
            )
            addInput(
                FormInput(FormInput.Kind.STRING, KEY_AUTHOR, "作者", "您的昵称")
            )
        }
    }

    override fun create(
        project: AndroJsProject,
        form: Form,
        listener: Project.OnProjectCreateListener?
    ) {
        AssetUtils.copyAsset(
            ContextLocal.currentContext(),
            "template/plugin.js",
            File(project.projectDir, AndroJsProject.MAIN_JS)
        )
        AssetUtils.copyAsset(
            ContextLocal.currentContext(),
            "RapidJSBridge.js",
            File(project.projectDir, "bridge.js")
        )
        ReplaceableText.fromAsset(ContextLocal.currentContext(), "template/program.json").apply {
            addReplaceContent("\${name}", form.getInput(Project.NAME).stringValue)
            addReplaceContent("\${id}", form.getInput(KEY_ID).stringValue)
            addReplaceContent("\${desc}", form.getInput(KEY_DESC).stringValue)
            addReplaceContent("\${author}", form.getInput(KEY_AUTHOR).stringValue)
        }.writeToFile(project.getPluginConfigFile())
        project.getChildFile(AndroJsProject.PLUGIN_LOCK).let {
            if (!it.exists()) {
                it.createNewFile()
            }
        }
        listener?.onSuccess()
    }
}