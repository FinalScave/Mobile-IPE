package studio.androjs.project.running

import com.rapid.api.Platform
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.framework.common.CommonDataKeys
import com.rapid.api.project.component.running.RunConfiguration
import com.rapid.api.project.component.running.RunConfiguration.ResultPresentation
import com.rapid.framework.data.DataHolder
import com.rapid.framework.data.notification.Notification
import com.rapid.framework.data.notification.NotificationAction
import com.rapid.framework.data.notification.NotificationLevel
import com.rapid.util.android.ContentUtils
import com.rapid.util.zip.ZipUtils
import studio.androjs.project.AndroJsProject
import java.io.File
import java.io.IOException
import java.util.LinkedList

class PackagePluginConfig(private val project: AndroJsProject) : BaseObject(), RunConfiguration {
    companion object {
        const val ID = "packagePlugin"
    }

    override fun getId(): String = ID

    override fun getName(): String = "打包结绳插件"

    override fun prepare(presentation: RunConfiguration.ReadyPresentation) {
        presentation.ready(false)
    }

    override fun run(presentation: ResultPresentation) {
        val files = scanFiles()
        try {
            val outputFile = project.getChildFile("build/${project.name}.rmx")
            if (outputFile.parentFile?.exists() == false) {
                outputFile.parentFile?.mkdir()
            }
            ZipUtils.zipFiles(files, outputFile)
            getProject().logger.info("已生成插件至$outputFile")
            presentation.onSuccess()
            showSharingNotification(outputFile.path)
        } catch (e: IOException) {
            e.printStackTrace()
            presentation.onFailure()
        }
    }

    private fun showSharingNotification(path: String) {
        runUI {
            val notification = Notification(
                Notification.GROUP_BUILD,
                "buildSuccess",
                "打包成功",
                "插件已生成至$path",
                arrayOf(object : NotificationAction {
                    override fun getTitle() = "分享插件"
                    override fun perform(arg: DataHolder) {
                        ContentUtils.shareFile(arg.getData(CommonDataKeys.ACTIVITY), path)
                    }
                })
            )
            Platform.getNotificationManager()
                .fire(NotificationLevel.INFO, notification)
        }
    }

    private fun scanFiles(): List<File> {
        val result: MutableList<File> = LinkedList()
        val files = project.projectDir.listFiles()
        if (files != null) {
            for (file in files) {
                if (isRootUsableFile(file)) {
                    result.add(file)
                }
            }
        }
        return result
    }

    private fun isRootUsableFile(file: File): Boolean {
        return when (file.name) {
            "build", ".cache", ".git", ".gitignore", "project.json", ".plugin" -> false
            else -> true
        }
    }
}
