package com.rapid.android.ui.widget.editor.completion;

import android.widget.Toast;

import com.rapid.api.Platform;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.lang.engine.completion.CompletionItemKind;
import com.rapid.api.lang.engine.completion.CompletionParams;
import com.rapid.api.lang.engine.completion.CompletionProvider;
import com.rapid.api.lang.engine.completion.CompletionResult;
import com.rapid.api.lang.engine.completion.InsertTextFormat;
import com.rapid.util.Pair;
import com.rapid.util.function.Consumer;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import io.github.rosemoe.sora.lang.completion.CompletionItem;
import io.github.rosemoe.sora.lang.completion.IpeCompletionItem;
import io.github.rosemoe.sora.lang.completion.IpeSimpleCompletionItem;
import io.github.rosemoe.sora.lang.completion.IpeSnippetCompletionItem;
import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.text.Cursor;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.component.EditorAutoCompletion;
import io.github.rosemoe.sora.widget.component.EditorCompletionAdapter;

/**
 * 继承自动补全，便于实现插件控制
 *
 * @author Scave
 */
public final class QiEditorAutoCompletion extends EditorAutoCompletion {

    private final CodeEditor editor;
    private EditorCompletionProvider editorCompletionProvider;
    private OnItemClickListener onItemClickListener;
    private Runnable whenDismiss;
    private List<CompletionItem> items;
    private CharPosition position;
    private int completionRequestGeneration;

    public QiEditorAutoCompletion(CodeEditor editor) {
        super(editor);
        this.editor = editor;
        layout.getCompletionList().setOnItemClickListener((parent, view, position, id) -> {
            try {
                CompletionItem item = items.get(position);
                if (item instanceof IpeCompletionItem) {
                    CompletionProvider completionProvider = Platform.getService(ProjectServiceKeys.LANGUAGE)
                            .getEngine(editor.getEditorLanguage()).getCompletion();
                    completionProvider.resolve(((IpeCompletionItem) item).completionItem);
                    if (onItemClickListener != null) {
                        onItemClickListener.onItemClick(((IpeCompletionItem) item).completionItem);
                    }
                }
                select(position);
            } catch (Throwable e) {
                Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void setEditorCompletionProvider(EditorCompletionProvider editorCompletionProvider) {
        this.editorCompletionProvider = editorCompletionProvider;
    }

    public void setOnItemClickListener(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    @Override
    public boolean select(int pos) {
        if (pos == -1) {
            return false;
        }
        var adpView = layout.getCompletionList();
        var item = ((EditorCompletionAdapter) adpView.getAdapter()).getItem(pos);
        Cursor cursor = editor.getCursor();
        if (!cursor.isSelected()) {
            cancelShowUp = true;
            editor.restartInput();
            editor.getText().beginBatchEdit();
            item.performCompletion(editor, editor.getText(), position);
            editor.getText().endBatchEdit();
            editor.updateCursor();
            cancelShowUp = false;
            editor.restartInput();
        }
        hide();
        return true;
    }

    @Override
    public void requireCompletion() {
        if (cancelShowUp || !isEnabled()) {
            return;
        }
        Content text = editor.getText();
        if (text.getCursor().isSelected() || checkNoCompletion()) {
            hide();
            return;
        }
        if (!needsCompletionAtCursor(text)) {
            hide();
            return;
        }
        if (System.nanoTime() - requestTime < editor.getProps().cancelCompletionNs) {
            int generation = ++completionRequestGeneration;
            long delayMillis = Math.max(1L, editor.getProps().cancelCompletionNs / 1000000L);
            editor.postDelayedInLifecycle(() -> {
                if (generation == completionRequestGeneration) {
                    requireCompletion();
                }
            }, delayMillis);
            return;
        }

        cancelCompletion();
        requestTime = System.nanoTime();
        int generation = ++completionRequestGeneration;
        currentSelection = -1;

        if (editorCompletionProvider == null) {
            return;
        }

        if (!isShowing()) {
            show();
        }
        setLoading(true);

        this.position = editor.getCursor().left();
        editorCompletionProvider.complete(editor, pair -> {
            if (generation != completionRequestGeneration || cancelShowUp || !isEnabled()) {
                return;
            }
            CompletionParams completionParams = pair.getKey();
            CompletionResult result = pair.getValue();
            List<CompletionItem> items = convertCompletionItems(completionParams, result);
            this.items = items;
            if (lastAttachedItems == null || lastAttachedItems.get() != items) {
                adapter.attachValues(this, items);
                adapter.notifyDataSetInvalidated();
                lastAttachedItems = new WeakReference<>(items);
            } else {
                adapter.notifyDataSetChanged();
            }
            float newHeight = adapter.getItemHeight() * adapter.getCount();
            if (newHeight == 0) {
                setLoading(false);
                hide();
                return;
            }
            updateCompletionWindowPosition();
            setSize(getWidth(), (int) Math.min(newHeight, maxHeight));
            resetScrollPosition();
            if (!isShowing()) {
                show();
            }
            layout.getCompletionList().post(() -> {
                setLoading(false);
            });
        });
    }

    private boolean needsCompletionAtCursor(Content text) {
        CharPosition position = editor.getCursor().left();
        if (position.index <= 0 || position.column <= 0) {
            return false;
        }
        try {
            return editor.getEditorLanguage().isCompletionChar(text.charAt(position.index - 1));
        } catch (Throwable ignore) {
            return false;
        }
    }

    @Override
    public void dismiss() {
        super.dismiss();
        if (whenDismiss != null) {
            whenDismiss.run();
            whenDismiss = null;
        }
    }

    private static List<CompletionItem> convertCompletionItems(
            CompletionParams params, CompletionResult result) {
        List<CompletionItem> editorItems = new ArrayList<>();
        if (result == null || result.getItems() == null) {
            return editorItems;
        }
        List<com.rapid.api.lang.engine.completion.CompletionItem> items = result.getItems();
        for (com.rapid.api.lang.engine.completion.CompletionItem item : items) {
            if (item == null) {
                continue;
            }
            io.github.rosemoe.sora.lang.completion.CompletionItem tmp;
            if (item.kind == CompletionItemKind.Snippet || item.insertTextFormat == InsertTextFormat.SNIPPET) {
                tmp = new IpeSnippetCompletionItem(item, params);
            } else {
                tmp = new IpeSimpleCompletionItem(item, params);
            }
            editorItems.add(tmp);
        }
        return editorItems;
    }

    public interface EditorCompletionProvider {
        void complete(CodeEditor codeEditor, Consumer<Pair<CompletionParams, CompletionResult>> consumer);
    }

    public interface OnItemClickListener {
        void onItemClick(com.rapid.api.lang.engine.completion.CompletionItem item);
    }
}
