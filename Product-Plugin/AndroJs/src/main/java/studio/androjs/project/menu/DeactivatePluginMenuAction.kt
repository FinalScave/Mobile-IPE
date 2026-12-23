package studio.androjs.project.menu

import android.graphics.drawable.Drawable
import android.widget.Toast
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.api.framework.project.menu.BaseProjectMenuAction
import com.rapid.api.project.Project
import studio.androjs.R
import studio.androjs.project.running.RunAsPluginConfig
import studio.androjs.util.ContextLocal

class DeactivatePluginMenuAction : BaseProjectMenuAction() {
    override fun perform(arg: Project?) {
        if (RunAsPluginConfig.deactivateJsPlugin(arg)) {
            Toast.makeText(activity, "已关闭插件", Toast.LENGTH_SHORT).show()
        } else {
            QiBottomDialog.show(
                activity,
                "提示",
                "插件关闭失败，可能需要重启App才能完全关闭"
            )
        }
    }

    override fun getId(): String = "deactivateJsPlugin"

    override fun getTitle(): String = "关闭插件"

    override fun getIcon(): Drawable = ContextLocal.getDrawable(R.drawable.ic_js_plugin_deactivate)

    override fun isEnabled(arg: Project?): Boolean = RunAsPluginConfig.getJsPlugin(arg) != null
}