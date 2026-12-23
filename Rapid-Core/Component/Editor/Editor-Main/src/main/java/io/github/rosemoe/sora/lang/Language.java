/*
 *    sora-editor - the awesome code editor for Android
 *    https://github.com/Rosemoe/sora-editor
 *    Copyright (C) 2020-2022  Rosemoe
 *
 *     This library is free software; you can redistribute it and/or
 *     modify it under the terms of the GNU Lesser General Public
 *     License as published by the Free Software Foundation; either
 *     version 2.1 of the License, or (at your option) any later version.
 *
 *     This library is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *     Lesser General Public License for more details.
 *
 *     You should have received a copy of the GNU Lesser General Public
 *     License along with this library; if not, write to the Free Software
 *     Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301
 *     USA
 *
 *     Please contact Rosemoe by email 2073412493@qq.com if you need
 *     additional information or have any questions
 */
package io.github.rosemoe.sora.lang;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.UiThread;
import androidx.annotation.WorkerThread;

import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.LanguageEngine;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionItemKind;
import com.rapid.api.lang.engine.completion.CompletionParams;
import com.rapid.api.lang.engine.completion.CompletionProvider;
import com.rapid.api.lang.engine.completion.CompletionResult;
import com.rapid.api.lang.engine.completion.InsertTextFormat;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFileSystems;
import com.rapid.framework.vfs.UnsupportedProtocolException;

import java.net.URI;
import java.util.List;

import io.github.rosemoe.sora.lang.analysis.AnalyzeManager;
import io.github.rosemoe.sora.lang.completion.CompletionCancelledException;
import io.github.rosemoe.sora.lang.completion.CompletionHelper;
import io.github.rosemoe.sora.lang.completion.CompletionPublisher;
import io.github.rosemoe.sora.lang.completion.IpeSimpleCompletionItem;
import io.github.rosemoe.sora.lang.completion.IpeSnippetCompletionItem;
import io.github.rosemoe.sora.lang.format.Formatter;
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandler;
import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.text.ContentReference;
import io.github.rosemoe.sora.widget.SymbolPairMatch;

/**
 * Language for editor
 * <p>
 * A Language helps editor to highlight text and provide auto-completion.
 * Implement this interface when you want to add new language support for editor.
 * <p>
 * <strong>NOTE:</strong> A language must not be single instance.
 * One language instance should always serve for only one editor.
 * It means that you should not give one language object to other editor instances
 * after it has been applied to one editor.
 *
 * @author Rosemoe
 */
public abstract class Language implements com.rapid.api.lang.Language {

    /**
     * Set the thread's interrupted flag by calling {@link Thread#interrupt()}.
     * <p>
     * Throw {@link io.github.rosemoe.sora.lang.completion.CompletionCancelledException} exceptions
     * from {@link ContentReference} and {@link CompletionPublisher}.
     * <p>
     * Set thread's flag for abortion.
     */
    public final static int INTERRUPTION_LEVEL_STRONG = 0;
    /**
     * Throw {@link io.github.rosemoe.sora.lang.completion.CompletionCancelledException} exceptions
     * from {@link ContentReference} and {@link CompletionPublisher}.
     * <p>
     * Set thread's flag for abortion.
     */
    public final static int INTERRUPTION_LEVEL_SLIGHT = 1;
    /**
     * Throw {@link io.github.rosemoe.sora.lang.completion.CompletionCancelledException} exceptions
     * from {@link ContentReference}
     * <p>
     * Set thread's flag for abortion.
     */
    public final static int INTERRUPTION_LEVEL_NONE = 2;

    /**
     * Get {@link AnalyzeManager} of the language.
     * This is called from time to time by the editor. Cache your instance please.
     */
    @NonNull
    public abstract AnalyzeManager getAnalyzeManager();

    /**
     * Get the interruption level for auto-completion.
     *
     * @see #INTERRUPTION_LEVEL_STRONG
     * @see #INTERRUPTION_LEVEL_SLIGHT
     * @see #INTERRUPTION_LEVEL_NONE
     */
    public abstract int getInterruptionLevel();

    /**
     * Request to auto-complete the code at the given {@code position}.
     * This is called in a worker thread other than UI thread.
     *
     * @param content        Read-only reference of content
     * @param position       The position for auto-complete
     * @param publisher      The publisher used to update items
     * @param extraArguments Arguments set by {@link io.github.rosemoe.sora.widget.CodeEditor#setText(CharSequence, Bundle)}
     * @throws io.github.rosemoe.sora.lang.completion.CompletionCancelledException This thread can be abandoned
     *                                                                             by the editor framework because the auto-completion items of
     *                                                                             this invocation are no longer needed by the user. This can either be thrown
     *                                                                             by {@link ContentReference} or {@link CompletionPublisher}. How the exceptions will be thrown is according to
     *                                                                             your settings: {@link #getInterruptionLevel()}
     * @see ContentReference
     * @see CompletionPublisher
     * @see #getInterruptionLevel()
     * @see CompletionHelper#checkCancelled()
     */
    @WorkerThread
    public void requireAutoComplete(@NonNull ContentReference content, @NonNull CharPosition position,
                                    @NonNull CompletionPublisher publisher,
                                    @NonNull Bundle extraArguments) throws CompletionCancelledException {
        LanguageManager provider = Rapid.getInstance().getService(ProjectServiceKeys.LANGUAGE);
        LanguageEngine engines = provider.getEngine(this);
        CompletionProvider completionProvider = engines.getCompletion();
        CompletionParams params = new CompletionParams();
        params.position = new Position(position.line, position.column, position.index);
        params.partial = extraArguments.getString(Editor.COMPLETION_PARTIAL);
        params.triggerChar = extraArguments.getChar(Editor.COMPLETION_TRIGGER_CHAR);
        params.content = content.toString();
        params.lineText = content.getLine(position.line);
        URI uri = (URI) extraArguments.getSerializable(Editor.COMPLETION_URI);
        try {
            params.virtualFile = VirtualFileSystems.getInstance().makeVirtualFile(uri);
        } catch (UnsupportedProtocolException e) {
            // ignore
            return;
        }
        CompletionResult result = new CompletionResult();
        CancellationToken cancellationToken = new CancellationToken();
        cancellationToken.isCancellationRequested = false;
        completionProvider.complete(params, result, cancellationToken);
        if (!result.isEmpty()){
            List<CompletionItem> items = result.getItems();
            for (CompletionItem item : items) {
                if (item == null) {
                    continue;
                }
                io.github.rosemoe.sora.lang.completion.CompletionItem tmp;
                if (item.kind == CompletionItemKind.Snippet || item.insertTextFormat == InsertTextFormat.SNIPPET) {
                    tmp = new IpeSnippetCompletionItem(item, params);
                } else {
                    tmp = new IpeSimpleCompletionItem(item, params);
                }
                publisher.addItem(tmp);
            }
        }
    }

    public boolean needsCompletion(ContentReference content, CharPosition position) {
        char ch = content.charAt(position.index - 1);
        return isCompletionChar(ch);
    }

    public boolean isCompletionChar(char ch) {
        return ch == '.' || Character.isJavaIdentifierPart(ch);
    }

    /**
     * Get advance for indent
     *
     * @param content Content of a line
     * @return Advance space count
     */
    @UiThread
    public abstract int getIndentAdvance(@NonNull ContentReference content, int line, int column);

    /**
     * Get delta indent spaces count.
     *
     * @param content          Content of given line.
     * @param line             0-indexed line number. The indentation is applied on line index: {@code line + 1}.
     * @param column           Column on the given line, where a line separator is inserted.
     * @param spaceCountOnLine The number of spaces on {@code line}.
     * @param tabCountOnLine   The number of tabs on {@code line}.
     * @return Delta count of indent spaces. It can be a negative/positive number or zero.
     */
    @UiThread
    public int getIndentAdvance(
            @NonNull ContentReference content,
            int line,
            int column,
            int spaceCountOnLine,
            int tabCountOnLine
    ) {
        return getIndentAdvance(content, line, column);
    }

    /**
     * Use tab to format
     */
    @UiThread
    public abstract boolean useTab();


    /**
     * Get the code formatter for the current language.
     *
     * @return The code formatter for the current language.
     */
    @UiThread
    public abstract Formatter getFormatter();

    /**
     * Returns language specified symbol pairs.
     * The method is called only once when the language is applied.
     */
    @UiThread
    public abstract SymbolPairMatch getSymbolPairs();

    /**
     * Get newline handlers of this language.
     * This method is called each time the user presses ENTER key.
     * <p>
     * Pay attention to the performance as this method is called frequently
     *
     * @return NewlineHandlers , maybe null
     */
    @UiThread
    @Nullable
    public abstract NewlineHandler[] getNewlineHandlers();

    /**
     * Get newline handlers of this language.
     * This method is called each time the user types a single character (or a single code point)
     * and some text is currently selected.
     * <p>
     * Pay attention to the performance as this method is called frequently
     *
     * @return QuickQuoteHandler, maybe null
     */
    @UiThread
    @Nullable
    public QuickQuoteHandler getQuickQuoteHandler() {
        return null;
    }

    /**
     * Destroy this {@link Language} object.
     * <p>
     * When called, you should stop your resource-taking actions and remove any reference
     * of editor or other objects related to editor (such as references to text in editor) to avoid
     * memory leaks and resource waste.
     */
    public void destroy() {

    }

}
