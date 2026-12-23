package cn.tiecode.android.page

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import cn.tiecode.android.project.TiecodeAppProject
import cn.tiecode.foundation.lang.tly.TLYLanguage
import cn.tiecode.foundation.menu.editor.action.EditLayoutAction
import com.rapid.android.ui.app.CodePluginPage
import com.rapid.android.ui.widget.editor.completion.QiEditorAutoCompletion
import com.rapid.api.Platform
import com.rapid.api.framework.project.ProjectDataKeys
import com.rapid.api.lang.engine.CancellationToken
import com.rapid.api.lang.engine.completion.CompletionParams
import com.rapid.api.lang.engine.completion.CompletionResult
import com.rapid.api.project.Project
import com.rapid.api.project.service.LanguageManager
import com.rapid.framework.data.document.Position
import com.rapid.framework.vfs.text.TextVirtualFile
import com.rapid.util.Pair
import com.rapid.util.file.FileUtils
import io.github.rosemoe.sora.widget.CodeEditor
import io.github.rosemoe.sora.widget.component.EditorAutoCompletion
import java.io.File
import java.io.IOException

class TieAppLocalCodePage : CodePluginPage() {

    private var name: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        editor.setLanguage(TLYLanguage())
        setupCompletion()
        val intent = intent
        intent ?: return
        this.name = intent.getStringExtra(EditLayoutAction.KEY_CLASS_NAME)
        val path = intent.getStringExtra(EditLayoutAction.KEY_LAYOUT_FILE)
        path ?: return
        name?.let {
            setTitle(name)
        }
        try {
            editor.setText(FileUtils.readFile(path))
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun setupCompletion() {
        val completion = editor.getComponent(EditorAutoCompletion::class.java) as? QiEditorAutoCompletion ?: return
        completion.setEditorCompletionProvider { codeEditor, consumer ->
            val params = createCompletionParams(codeEditor)
            val result = CompletionResult()
            if (params == null) {
                consumer.accept(Pair(null, result))
                return@setEditorCompletionProvider
            }
            val languageManager = Platform.getProjectFramework()
                .activeManager
                ?.getService(LanguageManager::class.java)
            val completionProvider = languageManager
                ?.getEngine(TLYLanguage.ID)
                ?.completion
            if (completionProvider != null) {
                try {
                    val token = CancellationToken()
                    token.isCancellationRequested = false
                    completionProvider.complete(params, result, token)
                } catch (ignore: Throwable) {
                }
            }
            consumer.accept(Pair(params, result))
        }
    }

    private fun createCompletionParams(codeEditor: CodeEditor): CompletionParams? {
        val left = codeEditor.cursor.left()
        val text = codeEditor.text
        if (left.index <= 0 || left.column <= 0) {
            return null
        }
        val triggerChar = try {
            text.charAt(left.line, left.column - 1)
        } catch (ignore: Throwable) {
            return null
        }
        if (!codeEditor.editorLanguage.isCompletionChar(triggerChar)) {
            return null
        }
        val lineText = text.getLine(left.line).toString()
        return CompletionParams().also {
            it.virtualFile = TextVirtualFile("${name ?: "layout"}.tly", text.toString())
            it.position = Position(left.line, left.column, left.index)
            it.content = text.toString()
            it.lineText = lineText
            it.partial = getPartial(lineText, left.column)
            it.triggerChar = triggerChar
        }
    }

    private fun getPartial(lineText: String, column: Int): String {
        var start = column
        while (start > 0 && Character.isJavaIdentifierPart(lineText[start - 1])) {
            start--
        }
        return lineText.substring(start, column)
    }

    override fun onBack(): Boolean {
        val project = getData(ProjectDataKeys.PROJECT) as TiecodeAppProject
        val layoutFile: File = project.getChildFile("${Project.DIR_CACHE}/layout/$name.tly", true)
        try {
            FileUtils.writeFile(editor.text.toString(), layoutFile)
        } catch (e: IOException) {
            e.printStackTrace()
        }
        val intent = Intent()
        intent.putExtra(EditLayoutAction.KEY_LAYOUT_FILE, layoutFile.path)
        setResult(Activity.RESULT_OK, intent)
        return true
    }
}
