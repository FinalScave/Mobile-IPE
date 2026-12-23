package io.github.rosemoe.sora.util;

import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.framework.data.document.Position;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.widget.CodeEditor;

public final class TextEditUtils {

    private TextEditUtils() {
    }

    public static void performTextEdits(CodeEditor editor, List<TextEdit> edits) {
        if (edits == null) {
            return;
        }
        // Apply edits from the end of the document to keep earlier ranges stable.
        Collections.sort(edits, new Comparator<TextEdit>() {
            @Override
            public int compare(TextEdit t1, TextEdit t2) {
                if (t1.range.start.equals(t1.range.end)) {
                    return 1;
                }
                return -t1.range.start.compareTo(t2.range.start);
            }
        });
        Content text = editor.getText();
        for (int i = 0, size = edits.size(); i < size; i++) {
            TextEdit additionalEdit = edits.get(i);
            Position start = additionalEdit.range.start;
            Position end = additionalEdit.range.end;
            String newText = additionalEdit.newText;
            text.replace(start.line, start.character, end.line, end.character, newText);
        }
    }

    public static void performTextEditsDeprecated(CodeEditor editor, List<TextEdit> edits) {
        if (edits == null) {
            return;
        }
        Content text = editor.getText();
        for (TextEdit additionalEdit : edits) {
            Position start = additionalEdit.range.start;
            Position end = additionalEdit.range.end;
            if (start.index == -1) {
                start.index = editor.getCursor().getIndexer().getCharIndex(start.line, start.character);
            }
            if (end != null && end.index == -1) {
                end.index = editor.getCursor().getIndexer().getCharIndex(end.line, end.character);
            }
        }
        for (int i = 0, size = edits.size(); i < size; i++) {
            TextEdit additionalEdit = edits.get(i);
            Position start = additionalEdit.range.start;
            Position end = additionalEdit.range.end;
            String newText = additionalEdit.newText;
            if (start != null && end != null) {
                int oldLength = end.index - start.index;
                int offset = newText.length() - oldLength;
                text.replace(start.line, start.character, end.line, end.character, newText);
                updateIndex(edits, i + 1, start.index, offset);
                int leftIndex = newText.indexOf("$0");
                if (leftIndex != -1) {
                    leftIndex = start.index + leftIndex;
                    text.delete(leftIndex, leftIndex + 2);
                    int charLine = editor.getCursor().getIndexer().getCharLine(leftIndex);
                    int charColumn = editor.getCursor().getIndexer().getCharColumn(leftIndex);
                    editor.setSelection(charLine, charColumn);
                    int rightIndex = newText.indexOf("$1");
                    if (rightIndex != -1) {
                        rightIndex = start.index + rightIndex - 2;
                        int length = rightIndex - leftIndex;
                        text.delete(rightIndex, rightIndex + 2);
                        int endLine = editor.getCursor().getIndexer().getCharLine(rightIndex);
                        editor.setSelectionRegion(charLine, charColumn,
                                endLine, charColumn + length);
                    }
                }
            } else if (start != null && start.index != -1) {
                int insertLine = editor.getCursor().getIndexer().getCharLine(start.index);
                int insertColumn = editor.getCursor().getIndexer().getCharColumn(start.index);
                text.insert(insertLine, insertColumn, newText);
                updateIndex(edits, i + 1, start.index, newText.length());
            }
        }
    }

    private static void updateIndex(List<TextEdit> edits, int startItem, int startCursor, int offset) {
        for (int i = startItem; i < edits.size(); i++) {
            TextEdit edit = edits.get(i);
            if (edit.range.start.index > startCursor) {
                edit.range.start.index += offset;
            }
            if (edit.range.end != null && edit.range.end.index > startCursor) {
                edit.range.end.index += offset;
            }
        }
    }
}
