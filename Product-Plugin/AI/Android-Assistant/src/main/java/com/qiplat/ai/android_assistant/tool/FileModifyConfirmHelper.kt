package com.qiplat.ai.android_assistant.tool

import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.api.Platform
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.framework.domain.DomainDataKeys
import com.rapid.framework.vfs.local.LocalVirtualFile
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicBoolean

object FileModifyConfirmHelper {
    @Volatile
    private var skipConfirmation = false

    /** 重置确认状态 */
    fun reset() {
        skipConfirmation = false
    }

    /**
     * 请求用户确认文件修改。后台线程调用，阻塞等待。
     * @param filePath 文件相对路径
     * @param description 操作描述（如"写入文件"或"替换内容"）
     * @return true=用户确认，false=用户取消
     */
    fun confirm(filePath: String, description: String): Boolean {
        if (skipConfirmation) return true

        val result = AtomicBoolean(false)
        val latch = CountDownLatch(1)

        Platform.runUI {
            val activity = Platform.getActivity()

            val layout = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                val dp16 = (16 * resources.displayMetrics.density).toInt()
                setPadding(dp16, 0, dp16, 0)
            }
            val messageView = TextView(activity).apply {
                text = "AI 请求${description}：\n${filePath}"
                textSize = 14f
            }
            val checkBox = CheckBox(activity).apply {
                text = "本次使用不再询问"
                val dp8 = (8 * resources.displayMetrics.density).toInt()
                setPadding(0, dp8, 0, 0)
            }
            layout.addView(messageView)
            layout.addView(checkBox)

            val dialog = QiBottomDialog(activity)
                .setTitle("文件修改确认")
                .setContentView(layout)
                .setCancelable(false)

            dialog.setPositiveButton("确认") {
                if (checkBox.isChecked) skipConfirmation = true
                result.set(true)
                dialog.dismiss()
                latch.countDown()
            }
            dialog.setNegativeButton("取消") {
                dialog.dismiss()
                latch.countDown()
            }
            dialog.show()
        }

        latch.await()
        return result.get()
    }

    /**
     * 如果文件已在编辑器中打开，则刷新其内容。
     */
    fun refreshOpenEditor(file: File) {
        Platform.runUI {
            try {
                val windows = Platform.getData(DomainDataKeys.WINDOWS) ?: return@runUI
                val virtualFile = LocalVirtualFile(file)
                val window = windows.findWindow(virtualFile)
                if (window is Editor) {
                    window.openVirtualFile(virtualFile)
                }
            } catch (_: Exception) {
            }
        }
    }
}
