package com.qiplat.develop.framework.domain.editor;

import com.rapid.api.ext.file.VirtualFileReader;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.framework.data.document.Document;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.TextDocument;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.util.function.Consumer;

import java.util.List;

public final class DocumentEditUtils {

    public static Document makeDocument(VirtualFile virtualFile) {
        String text = VirtualFileReader.readString(virtualFile);
        return new TextDocument(text);
    }

    public static void performTextEdits(Document document, List<TextEdit> edits) {
        if (edits == null) {
            return;
        }
        //填充索引
        for (TextEdit additionalEdit : edits) {
            Position start = additionalEdit.range.start;
            Position end = additionalEdit.range.end;
            if (start.index == -1) {
                start.index = document.getCharIndex(start.line, start.character);
            }
            if (end != null && end.index == -1) {
                end.index = document.getCharIndex(end.line, end.character);
            }
        }
        // 进行编辑
        for (int i = 0, size = edits.size(); i < size; i++) {
            TextEdit additionalEdit = edits.get(i);
            Position start = additionalEdit.range.start;
            Position end = additionalEdit.range.end;
            String newText = additionalEdit.newText;
            if (start != null && end != null) {
                // 要替换的区域，即原来文本的长度
                int oldLength = end.index - start.index;
                // 通过新旧文本的长度差，可以得出该次编辑后索引偏移变化
                int offset = newText.length() - oldLength;
                document.replace(start.line, start.character, end.line, end.character, newText);
                // 每替换一次就要刷新剩下的TextEdit的索引
                updateIndex(edits, i + 1, start.index, offset);
            } else if (start != null && start.index != -1) {
                int insertLine = document.getIndexer().getCharLine(start.index);
                int insertColumn = document.getIndexer().getCharColumn(start.index);
                document.insert(insertLine, insertColumn, newText);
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
