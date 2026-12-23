package cn.tiecode.android.event

import cn.tiecode.compiler.foundation.TCPosition
import cn.tiecode.compiler.foundation.TCRange
import cn.tiecode.compiler.ide.TCCursorParams
import cn.tiecode.compiler.ide.TCSmartEnterKind
import cn.tiecode.foundation.lang.tie.TCConvertUtil
import cn.tiecode.foundation.lang.tie.TiecodeLanguage
import cn.tiecode.foundation.lang.tie.TiecodeLanguageFactory
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageEngine
import cn.tiecode.foundation.project.TiecodeProjectManager
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog
import com.qiplat.open.ui.widget.selector.file.FileItem
import com.rapid.android.ui.widget.dialog.FileSelectorDialog
import com.rapid.android.ui.widget.editor.QiCodeEditor
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.component.widget.window.Window
import com.rapid.api.component.widget.window.Windows
import com.rapid.api.ext.framework.BaseEvent
import com.rapid.api.framework.domain.window.WindowEvent
import com.rapid.api.lang.engine.CancellationToken
import com.rapid.api.lang.engine.baseModel.TextEdit
import com.rapid.api.project.CodeProjectManager
import com.rapid.framework.vfs.VirtualFile
import com.rapid.util.android.PathUtils
import com.tiecode.setting.TiecodeSettingsBuilder
import io.github.rosemoe.sora.event.ClickEvent
import io.github.rosemoe.sora.util.TextEditUtils
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class TieAppWindowEvent : BaseEvent(), WindowEvent {
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    override fun onWindowCreate(window: Window?, virtualFile: VirtualFile) {
        val extension = virtualFile.extension
        if (TiecodeLanguageFactory.FILE_EXT != extension) {
            return
        }
        val editor = window as QiCodeEditor
        editor.lineSpacingMultiplier = 1.7f
        editor.subscribeEvent(ClickEvent::class.java) { event, _ ->
            if (editor.isNavigationMode) {
                return@subscribeEvent
            }
            val line = event.line
            val column = event.column
            executor.execute {
                smartEnter(editor, line, column)
            }
        }
    }

    override fun onWindowAdd(window: Window?) {

    }

    override fun onWindowSelect(window: Window?) {

    }

    override fun onWindowRemove(window: Window?) {
    }

    override fun onSave(
        windows: Windows?,
        projectIsClosed: Boolean
    ) {
        if (projectFramework.activeManager !is TiecodeProjectManager
            || sharedPreferences.getBoolean(TiecodeSettingsBuilder.KEY_CODEDIAGNOSIS, true)
        ) {
            return
        }
        (windows?.activeWindow as? Editor)?.also {
            val languageManager =
                (projectFramework.activeManager as TiecodeProjectManager).languageManager
            val lintProvider =
                (languageManager.getEngine(TiecodeLanguage.ID) as TiecodeLanguageEngine).externalLintProvider
            val diagnostics = lintProvider.lint(it.virtualFile, CancellationToken())
            runUI {
                it.showDiagnostics(diagnostics)
            }
        }
    }

    private fun smartEnter(editor: QiCodeEditor, line: Int, column: Int) {
        val languageEngine =
            (projectFramework.activeManager as CodeProjectManager).languageManager.getEngine(
                TiecodeLanguage.ID
            ) as? TiecodeLanguageEngine ?: return
        val ideService = languageEngine.context.ideService ?: return
        val cursorParams = TCCursorParams()
        cursorParams.uri = editor.virtualFile.asURI()
        cursorParams.position = TCPosition(line, column)
        val smartEnterResult = ideService.smartEnter(cursorParams)
        runUI {
            when (smartEnterResult.kind) {
                TCSmartEnterKind.FILE -> {
                    showSelectFileButton(editor, smartEnterResult.replaceFormat, smartEnterResult.range)
                }

                TCSmartEnterKind.ENUMS -> {
                    showSelectPropertyButton(editor, smartEnterResult.enums, smartEnterResult.replaceFormat, smartEnterResult.range)
                }

                TCSmartEnterKind.SWITCH -> {
                    showSwitchButton(editor, smartEnterResult.replaceFormat, smartEnterResult.range, smartEnterResult.isTrue)
                }

                else -> {}
            }
        }
    }

    private fun showSelectFileButton(editor: QiCodeEditor, format: String, tcRange: TCRange) {
        editor.showInspiration()
        editor.setInspirationListener {
            editor.hidePanels()
            editor.hideSoftInput()
            val project = project
            val sheet = FileSelectorDialog(editor.context, project.projectDir)
            sheet.setOnPathSelectListener(object : FileSelectorDialog.OnPathSelectListener {
                override fun onFileSelect(file: FileItem) {
                    val path = if (editor.virtualFile.isFile) {
                        val parentDir = editor.virtualFile.parent.path
                        if (file.path.startsWith(project.projectDir.path)) {
                            PathUtils.relative(parentDir, file.path)
                        } else {
                            file.path
                        }
                    } else {
                        "路径错误"
                    }
                    performSmartEnterEdit(editor, format, tcRange, path)
                }
            })
            sheet.show()
        }
    }

    private fun showSelectPropertyButton(
        editor: QiCodeEditor,
        enums: MutableList<String>,
        format: String,
        tcRange: TCRange
    ) {
        editor.showInspiration()
        editor.setInspirationListener {
            editor.hidePanels()
            editor.hideSoftInput()
            val dialog = QiBottomListDialog.make(activity)
            dialog.setTitle("选择属性")
            dialog.setContentItems(enums) { _, _, position, _ ->
                performSmartEnterEdit(editor, format, tcRange, enums[position])
                dialog.dismiss()
            }
        }
    }

    private fun showSwitchButton(editor: QiCodeEditor, format: String, tcRange: TCRange, isTrue: Boolean) {
        editor.showInspiration()
        editor.setInspirationListener {
            editor.hidePanels()
            performSmartEnterEdit(editor, format, tcRange, if (isTrue) "假" else "真")
        }
    }

    private fun performSmartEnterEdit(editor: QiCodeEditor, format: String, tcRange: TCRange, value: String) {
        val edit = TextEdit()
        edit.newText = String.format(format, value)
        edit.range = TCConvertUtil.convertAsRapidRange(tcRange)
        TextEditUtils.performTextEdits(editor, listOf(edit))
    }
}
