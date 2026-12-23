package com.rapid.framework.data.document;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public class TextDocument implements Document {

    private final List<DocumentLine> lines;
    private final List<DocumentListener> documentListeners;
    private int textLength;
    private final Indexer indexer;

    public TextDocument() {
        this(null);
    }

    public TextDocument(CharSequence src) {
        if (src == null) {
            src = "";
        }
        textLength = 0;
        lines = new ArrayList<>();
        lines.add(new TextDocumentLine());
        documentListeners = new ArrayList<>();
        indexer = new IndexerCached(this);
        insert(0, 0, src);
    }

    private static boolean equals(DocumentLine a, DocumentLine b) {
        if (a.length() != b.length()) {
            return false;
        }
        for (int i = 0; i < a.length(); i++) {
            if (a.charAt(i) != b.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public char charAt(int index) {
        checkIndex(index);
        Position p = getIndexer().getCharPosition(index);
        return lines.get(p.line).charAt(p.character);
    }

    @Override
    public char charAt(int line, int column) {
        checkLineAndColumn(line, column);
        return lines.get(line).charAt(column);
    }

    @Override
    public int length() {
        return textLength;
    }

    @Override
    public CharSequence subSequence(int start, int end) {
        if (start > end) {
            throw new StringIndexOutOfBoundsException("start > end");
        }
        Position s = getIndexer().getCharPosition(start);
        Position e = getIndexer().getCharPosition(end);
        return subContentInternal(s.line, s.character, e.line, e.character);
    }

    @Override
    public DocumentLine getLine(int line) {
        return lines.get(line);
    }

    @Override
    public LineSeparator getLineSeparator(int line) {
        return lines.get(line).getLineSeparator();
    }

    @Override
    public int getLineCount() {
        return lines.size();
    }

    @Override
    public int getColumnCount(int line) {
        return getLine(line).length();
    }

    @Override
    public String getLineString(int line) {
        checkLine(line);
        return lines.get(line).toString();
    }

    @Override
    public void getRegionOnLine(int line, int start, int end, char[] dest, int offset) {
        lines.get(line).getChars(start, end, dest, offset);
    }

    @Override
    public void getLineChars(int line, char[] dest) {
        getRegionOnLine(line, 0, getColumnCount(line), dest, 0);
    }

    @Override
    public int getCharIndex(int line, int column) {
        return getIndexer().getCharIndex(line, column);
    }

    @Override
    public void insert(int line, int column, CharSequence text) {
        insertInternal(line, column, text);
    }

    private void insertInternal(int line, int column, CharSequence text) {
        checkLineAndColumn(line, column);
        if (text == null) {
            throw new IllegalArgumentException("text can not be null");
        }

        int workLine = line;
        int workIndex = column;
        if (workIndex == -1) {
            workIndex = 0;
        }
        DocumentLine currLine = lines.get(workLine);
        InsertTextHelper helper = InsertTextHelper.forInsertion(text);
        int type, peekType = InsertTextHelper.TYPE_EOF;
        boolean fromPeek = false;
        List<TextDocumentLine> newLines = new LinkedList<>();
        LineSeparator startSeparator = currLine.getLineSeparator();
        while (true) {
            type = fromPeek ? peekType : helper.forward();
            fromPeek = false;
            if (type == InsertTextHelper.TYPE_EOF) {
                break;
            }
            if (type == InsertTextHelper.TYPE_LINE_CONTENT) {
                currLine.insert(workIndex, text, helper.getIndex(), helper.getIndexNext());
                workIndex += helper.getIndexNext() - helper.getIndex();
            } else {
                LineSeparator separator = LineSeparator.fromSeparatorString(text, helper.getIndex(), helper.getIndexNext());
                currLine.setLineSeparator(separator);

                // Peek!
                peekType = helper.forward();
                fromPeek = true;

                TextDocumentLine newLine = new TextDocumentLine(currLine.length() - workIndex + helper.getIndexNext() - helper.getIndex() + 10);
                newLine.insert(0, currLine, workIndex, currLine.length());
                currLine.delete(workIndex, currLine.length());
                workIndex = 0;
                currLine = newLine;
                newLines.add(newLine);
                workLine++;
            }
        }
        currLine.setLineSeparator(startSeparator);
        lines.addAll(line + 1, newLines);
        helper.recycle();
        textLength += text.length();
        this.dispatchAfterInsert(line, column, workLine, workIndex, text);
    }

    @Override
    public void delete(int start, int end) {
        checkIndex(start);
        checkIndex(end);
        Position startPos = getIndexer().getCharPosition(start);
        Position endPos = getIndexer().getCharPosition(end);
        if (start != end) {
            deleteInternal(startPos.line, startPos.character, endPos.line, endPos.character);
        }
    }

    @Override
    public void delete(int startLine, int columnOnStartLine, int endLine, int columnOnEndLine) {
        deleteInternal(startLine, columnOnStartLine, endLine, columnOnEndLine);
    }

    private void deleteInternal(int startLine, int columnOnStartLine, int endLine, int columnOnEndLine) {
        StringBuilder changedContent = new StringBuilder();
        if (startLine == endLine) {
            checkLineAndColumn(endLine, columnOnEndLine);
            checkLineAndColumn(startLine, columnOnStartLine);
            DocumentLine curr = lines.get(startLine);
            int len = curr.length();
            if (columnOnStartLine < 0 || columnOnEndLine > len || columnOnStartLine > columnOnEndLine) {
                throw new StringIndexOutOfBoundsException("invalid bounds");
            }

            changedContent.append(curr, columnOnStartLine, columnOnEndLine);
            curr.delete(columnOnStartLine, columnOnEndLine);
            textLength -= columnOnEndLine - columnOnStartLine;
        } else if (startLine < endLine) {
            checkLineAndColumn(startLine, columnOnStartLine);
            checkLineAndColumn(endLine, columnOnEndLine);

            for (int i = startLine + 1; i <= endLine - 1; i++) {
                DocumentLine line = lines.get(i);
                LineSeparator separator = lines.get(i).getLineSeparator();
                textLength -= line.length() + separator.getLength();
                changedContent.append(line).append(separator.getContent());
            }
            if (endLine > startLine + 1) {
                lines.subList(startLine + 1, endLine).clear();
            }

            int currEnd = startLine + 1;
            DocumentLine start = lines.get(startLine);
            DocumentLine end = lines.get(currEnd);
            textLength -= start.length() - columnOnStartLine;
            changedContent.insert(0, start, columnOnStartLine, start.length())
                    .insert(start.length() - columnOnStartLine, start.getLineSeparator().getContent());
            start.delete(columnOnStartLine, start.length());
            textLength -= columnOnEndLine;
            changedContent.append(end, 0, columnOnEndLine);
            end.delete(0, columnOnEndLine);
            textLength -= start.getLineSeparator().getLength();
            lines.remove(currEnd);
            start.append(end);
            start.setLineSeparator(end.getLineSeparator());
        } else {
            throw new IllegalArgumentException("start line > end line");
        }
        this.dispatchAfterDelete(startLine, columnOnStartLine, endLine, columnOnEndLine, changedContent);
    }

    @Override
    public void replace(int startLine, int columnOnStartLine, int endLine, int columnOnEndLine, CharSequence text) {
        if (text == null) {
            throw new IllegalArgumentException("text can not be null");
        }
        deleteInternal(startLine, columnOnStartLine, endLine, columnOnEndLine);
        insertInternal(startLine, columnOnStartLine, text);
    }

    @Override
    public void replace(int startIndex, int endIndex, @NonNull CharSequence text) {
        Position start = getIndexer().getCharPosition(startIndex);
        Position end = getIndexer().getCharPosition(endIndex);
        replace(start.line, start.character, end.line, end.character, text);
    }

    @Override
    public void addDocumentListener(DocumentListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener can not be null");
        }
        if (!documentListeners.contains(listener)) {
            documentListeners.add(listener);
        }
    }

    @Override
    public void removeDocumentListener(DocumentListener listener) {
        documentListeners.remove(listener);
    }

    @Override
    public Indexer getIndexer() {
        return indexer;
    }

    @Override
    public Document subDocument(int startLine, int startColumn, int endLine, int endColumn) {
        return subContentInternal(startLine, startColumn, endLine, endColumn);
    }

    private Document subContentInternal(int startLine, int startColumn, int endLine, int endColumn) {
        TextDocument c = new TextDocument();
        if (startLine == endLine) {
            DocumentLine line = lines.get(startLine);
            if (endColumn == line.length() + 1 && line.getLineSeparator() == LineSeparator.CRLF) {
                if (startColumn < endColumn) {
                    c.insert(0, 0, lines.get(startLine).subSequence(startColumn, line.length()));
                    c.lines.get(0).setLineSeparator(LineSeparator.CR);
                    c.textLength++;
                    c.lines.add(new TextDocumentLine());
                }
            } else {
                c.insert(0, 0, lines.get(startLine).subSequence(startColumn, endColumn));
            }
        } else if (startLine < endLine) {
            DocumentLine firstLine = lines.get(startLine);
            if (firstLine.getLineSeparator() == LineSeparator.CRLF) {
                if (startColumn <= firstLine.length()) {
                    c.insert(0, 0, firstLine.subSequence(startColumn, firstLine.length()));
                    c.lines.get(0).setLineSeparator(firstLine.getLineSeparator());
                    c.textLength += firstLine.getLineSeparator().getLength();
                } else if (startColumn == firstLine.length() + 1) {
                    c.lines.get(0).setLineSeparator(LineSeparator.LF);
                    c.textLength += LineSeparator.LF.getLength();
                } else {
                    throw new IndexOutOfBoundsException();
                }
            } else {
                c.insert(0, 0, firstLine.subSequence(startColumn, firstLine.length()));
                c.lines.get(0).setLineSeparator(firstLine.getLineSeparator());
                c.textLength += firstLine.getLineSeparator().getLength();
            }
            for (int i = startLine + 1; i < endLine; i++) {
                DocumentLine line = lines.get(i);
                c.lines.add(new TextDocumentLine(line));
                c.textLength += line.length() + line.getLineSeparator().getLength();
            }
            DocumentLine end = lines.get(endLine);
            if (endColumn == end.length() + 1 && end.getLineSeparator() == LineSeparator.CRLF) {
                TextDocumentLine newLine = new TextDocumentLine().insert(0, end, 0, endColumn - 1);
                c.lines.add(newLine);
                newLine.setLineSeparator(LineSeparator.CR);
                c.textLength += endColumn + 1;
            } else {
                c.lines.add(new TextDocumentLine().insert(0, end, 0, endColumn));
                c.textLength += endColumn;
            }
        } else {
            throw new StringIndexOutOfBoundsException("start > end");
        }
        return c;
    }

    @Override
    public boolean equals(Object anotherObject) {
        if (anotherObject instanceof TextDocument) {
            TextDocument content = (TextDocument) anotherObject;
            if (content.length() != this.length()) {
                return false;
            }
            for (int i = 0; i < this.getLineCount(); i++) {
                if (!equals(lines.get(i), content.lines.get(i))) {
                    return false;
                }
            }
            return true;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(lines, textLength);
    }

    @NonNull
    @Override
    public String toString() {
        return toStringBuilder().toString();
    }

    public StringBuilder toStringBuilder() {
        StringBuilder sb = new StringBuilder();
        appendToStringBuilder(sb);
        return sb;
    }

    public void appendToStringBuilder(StringBuilder sb) {
        sb.ensureCapacity(sb.length() + length());
        final int lines = getLineCount();
        for (int i = 0; i < lines; i++) {
            DocumentLine line = this.lines.get(i);
            line.appendTo(sb);
            sb.append(line.getLineSeparator().getContent());
        }
    }
    private void dispatchAfterDelete(int a, int b, int c, int d, CharSequence e) {
        if (indexer instanceof DocumentListener) {
            ((DocumentListener) indexer).onDelete(this, new Position(a, b), new Position(c, d), e);
        }
        for (DocumentListener lis : documentListeners) {
            lis.onDelete(this, new Position(a, b), new Position(c, d), e);
        }
    }

    private void dispatchAfterInsert(int a, int b, int c, int d, CharSequence e) {
        if (indexer instanceof DocumentListener) {
            ((DocumentListener) indexer).onInsert(this, new Position(a, b), new Position(c, d), e);
        }
        for (DocumentListener lis : documentListeners) {
            lis.onInsert(this, new Position(a, b), new Position(c, d), e);
        }
    }

    protected void checkIndex(int index) {
        if (index > length() || index < 0) {
            throw new StringIndexOutOfBoundsException("Index " + index + " out of bounds. length:" + length());
        }
    }

    protected void checkLine(int line) {
        if (line >= getLineCount() || line < 0) {
            throw new StringIndexOutOfBoundsException("Line " + line + " out of bounds. line count:" + getLineCount());
        }
    }

    protected void checkLineAndColumn(int line, int column) {
        checkLine(line);
        DocumentLine text = lines.get(line);
        int len = text.length() + text.getLineSeparator().getLength();
        if (column > len || column < 0) {
            throw new StringIndexOutOfBoundsException(
                    "Column " + column + " out of bounds. line: " + line + " , column count (line separator included):" + len);
        }
    }

    public Document copyText() {
        TextDocument n = new TextDocument(null);
        n.lines.remove(0);
        for (int i = 0; i < getLineCount(); i++) {
            DocumentLine line = lines.get(i);
            n.lines.add(new TextDocumentLine(line));
        }
        n.textLength = textLength;
        return n;
    }

    static class InsertTextHelper {

        private static final InsertTextHelper[] sCached = new InsertTextHelper[8];
        static int TYPE_LINE_CONTENT = 0;
        static int TYPE_NEWLINE = 1;
        static int TYPE_EOF = 2;
        private CharSequence text;
        private int index, indexNext, length;

        private synchronized static InsertTextHelper obtain() {
            for (int i = 0; i < sCached.length; i++) {
                if (sCached[i] != null) {
                    InsertTextHelper cache = sCached[i];
                    sCached[i] = null;
                    return cache;
                }
            }
            return new InsertTextHelper();
        }

        public static InsertTextHelper forInsertion(CharSequence text) {
            InsertTextHelper o = obtain();
            o.init(text);
            return o;
        }

        public void recycle() {
            synchronized (InsertTextHelper.class) {
                for (int i = 0; i < sCached.length; i++) {
                    if (sCached[i] == null) {
                        sCached[i] = this;
                        reset();
                        break;
                    }
                }
            }
        }

        private void init(CharSequence text) {
            this.text = text;
            index = -1;
            indexNext = 0;
            length = text.length();
        }

        public int getIndex() {
            return index;
        }

        public int getIndexNext() {
            return indexNext;
        }

        public int forward() {
            index = indexNext;
            if (index == length) {
                return TYPE_EOF;
            }
            char ch = text.charAt(index);
            switch (ch) {
                case '\n':
                    indexNext = index + 1;
                    return TYPE_NEWLINE;
                case '\r':
                    if (index + 1 < length && text.charAt(index + 1) == '\n') {
                        indexNext = index + 2;
                    } else {
                        indexNext = index + 1;
                    }
                    return TYPE_NEWLINE;
                default:
                    indexNext = index + 1;
                    while (indexNext < length) {
                        ch = text.charAt(indexNext);
                        if (ch == '\n' || ch == '\r') {
                            break;
                        }
                        indexNext++;
                    }
                    return TYPE_LINE_CONTENT;
            }
        }

        public void reset() {
            text = null;
            length = index = 0;
        }

    }

}