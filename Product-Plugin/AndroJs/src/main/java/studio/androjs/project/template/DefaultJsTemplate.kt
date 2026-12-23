package studio.androjs.project.template

import android.graphics.drawable.Drawable
import com.rapid.api.project.BaseTemplate
import com.rapid.api.project.Project
import com.rapid.framework.data.form.Form
import com.rapid.util.android.AssetUtils
import studio.androjs.project.AndroJsProject
import studio.androjs.util.ContextLocal
import java.io.File

class DefaultJsTemplate : BaseTemplate<AndroJsProject>() {
    override fun getName(): String = "默认模板"

    override fun getPicture(): Drawable? = null

    override fun getDefaultProjectName(): String = "我的JS工程"

    override fun getForm(): Form? {
        return null
    }

    override fun create(
        project: AndroJsProject,
        form: Form?,
        listener: Project.OnProjectCreateListener?
    ) {
        AssetUtils.copyAsset(
            ContextLocal.currentContext(),
            "template/main.js",
            File(project.projectDir, AndroJsProject.MAIN_JS)
        )
        listener?.onSuccess()
    }
}