package com.qiplat.develop.page.project.domain.util;

import com.rapid.android.ui.widget.editor.QiCodeEditor;
import com.rapid.android.ui.widget.editor.completion.QiEditorAutoCompletion;
import com.rapid.android.ui.widget.editor.event.ContentChangeFinishEvent;
import com.qiplat.develop.framework.project.lang.LanguageEngineDriver;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.lang.engine.LanguageEngine;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.project.service.LanguageManager;

import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.event.SelectionChangeEvent;
import io.github.rosemoe.sora.widget.component.EditorAutoCompletion;

public final class CodeEditorDriver {
    private CodeEditorDriver() { }

    private static class Holder {
        final static CodeEditorDriver INSTANCE = new CodeEditorDriver();
    }
    public static CodeEditorDriver getInstance() { return Holder.INSTANCE; }

    public void driveEditor(Editor editor, LanguageManager languageManager) {
        QiCodeEditor codeEditor = EditorHelper.tryGetQiCodeEditor(editor);
        if (codeEditor == null) {
            return;
        }
        LanguageEngine engine = languageManager.getEngine(editor.getLanguage());
        if (engine == null) {
            return;
        }
        addCodeAnalyzeSupport(codeEditor);
        addHoverAndCodeActionSupport(codeEditor);
    }

    private void addCodeAnalyzeSupport(QiCodeEditor codeEditor) {
        QiEditorAutoCompletion completion = (QiEditorAutoCompletion) codeEditor.getComponent(EditorAutoCompletion.class);
        completion.setEditorCompletionProvider((editor, consumer) -> {
            LanguageEngineDriver driver = LanguageEngineDriver.getInstance();
            driver.requestCompletion(codeEditor, consumer::accept);
        });
        completion.setOnItemClickListener(item -> {
            LanguageEngineDriver driver = LanguageEngineDriver.getInstance();
            driver.addStatistic(codeEditor.getLanguage().getId(), item.symbolName);
        });
        codeEditor.subscribeEvent(ContentChangeEvent.class, (event, unsubscribe) -> {
            LanguageEngineDriver driver = LanguageEngineDriver.getInstance();
            driver.cancelCompletion(codeEditor);
            driver.notifyDocumentChanged(
                    codeEditor,
                    event.getAction() == ContentChangeEvent.ACTION_SET_NEW_TEXT
            );
        });
        codeEditor.subscribeEvent(ContentChangeFinishEvent.class, (event, unsubscribe) -> {
            analyzeAfterCompletion(codeEditor, event);
        });
        LanguageEngineDriver.getInstance().notifyDocumentChanged(codeEditor, true);
    }

    private void analyzeAfterCompletion(QiCodeEditor codeEditor, ContentChangeFinishEvent event) {
        LanguageEngineDriver driver = LanguageEngineDriver.getInstance();
        driver.requestSemanticHighlight(codeEditor);
        driver.requestLint(codeEditor);
        if (event.getAction() == ContentChangeEvent.ACTION_INSERT) {
            String insertedText = event.getChangedText().toString();
            if (driver.shouldFormatting(codeEditor, insertedText)) {
                driver.requestFormatting(codeEditor);
            }
            if (driver.shouldShowSignatureHelp(codeEditor, insertedText)) {
                driver.requestSignatureHelp(codeEditor);
            }
        }
    }

    private void addHoverAndCodeActionSupport(QiCodeEditor codeEditor) {
        codeEditor.subscribeEvent(SelectionChangeEvent.class, (event, unsubscribe) -> {
            LanguageEngineDriver driver = LanguageEngineDriver.getInstance();
            if (codeEditor.isNavigationMode()) {
                driver.requestHover(codeEditor);
            }
        });
    }
}
