package io.github.rosemoe.sora.lang.completion;

import java.util.List;

import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.util.TextEditUtils;
import io.github.rosemoe.sora.widget.CodeEditor;

import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionParams;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class IpeSimpleCompletionItem extends IpeCompletionItem {

    public IpeSimpleCompletionItem(CompletionItem item,
                                   CompletionParams params) {
        super(item, params);
    }

    @Override
    public void performCompletion(CodeEditor editor, Content text, int line, int column) {
        String commitText = completionItem.insertText;
        if (commitText == null) {
            return;
        }
        if (!commitText.isEmpty()) {
            int prefixLength = params.partial.length();
            int cursorIndex = editor.getCursor().getIndexer().getCharIndex(line, column);
            if (prefixLength == 0) {
                text.insert(line, column, commitText);
            } else {
                text.replace(line, column - prefixLength, line, column, commitText);
            }
            int index = commitText.indexOf("$0");
            if (index != -1) {
                index = cursorIndex + index - prefixLength;
                int charLine = editor.getCursor().getIndexer().getCharLine(index);
                int charColumn = editor.getCursor().getIndexer().getCharColumn(index);
                text.delete(index, index + 2);
                editor.setSelection(charLine, charColumn);
            }
        }
        List<TextEdit> additionalEdits = completionItem.additionalTextEdits;
        TextEditUtils.performTextEdits(editor, additionalEdits);
    }
}