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
package io.github.rosemoe.sora.lang.completion;

import androidx.annotation.NonNull;

import java.util.List;

import io.github.rosemoe.sora.lang.completion.snippet.CodeSnippet;
import io.github.rosemoe.sora.lang.completion.snippet.parser.CodeSnippetParser;
import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.util.TextEditUtils;
import io.github.rosemoe.sora.widget.CodeEditor;

import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.framework.data.document.Position;
import com.rapid.api.lang.engine.completion.CompletionParams;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class IpeSnippetCompletionItem extends IpeCompletionItem {

    public IpeSnippetCompletionItem(CompletionItem item,
                                    CompletionParams params) {
        super(item, params);
    }

    @Override
    public void performCompletion(@NonNull CodeEditor editor, @NonNull Content text, @NonNull CharPosition position) {
        int actionIndex = position.index;
        if (!completionItem.insertText.isEmpty()) {
            int prefixLength = params.partial.length();
            if (prefixLength > 0) {
                text.delete(actionIndex - prefixLength, actionIndex);
                actionIndex -= prefixLength;
            }
            CodeSnippet snippet = CodeSnippetParser.parse(completionItem.insertText);
            editor.getSnippetController().startSnippet(actionIndex, snippet, "");
        }
        List<TextEdit> edits = completionItem.additionalTextEdits;
        if (edits == null || edits.size() == 0) {
            return;
        }
        if (edits.size() > 1) {
            TextEditUtils.performTextEdits(editor, edits.subList(1, edits.size() - 1));
        }
        TextEdit edit = edits.get(0);
        Position start = edit.range.start;
        Position end = edit.range.end;
        if (start == null) {
            return;
        }
        String newText = edit.newText;
        if (end == null) {
            text.insert(start.line, start.character, newText);
        } else {
            actionIndex = editor.getText().getCharIndex(start.line, start.character);
            text.delete(start.line, start.character, end.line, end.character);
            CodeSnippet snippet = CodeSnippetParser.parse(newText);
            editor.getSnippetController().startSnippet(actionIndex, snippet, "");
        }
    }

    @Override
    public void performCompletion(@NonNull CodeEditor editor, @NonNull Content text, int line, int column) {
        // do nothing
    }
}
