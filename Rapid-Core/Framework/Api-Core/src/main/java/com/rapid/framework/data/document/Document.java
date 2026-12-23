package com.rapid.framework.data.document;

/**
 * 文档类接口
 */
public interface Document extends CharSequence {

    char charAt(int index);

    char charAt(int line, int column);

    int length();

    CharSequence subSequence(int start, int end);

    DocumentLine getLine(int line);

    LineSeparator getLineSeparator(int line);

    int getLineCount();

    int getColumnCount(int line);

    String getLineString(int line);

    void getRegionOnLine(int line, int start, int end, char[] dest, int offset);

    void getLineChars(int line, char[] dest);

    int getCharIndex(int line, int column);

    void insert(int line, int column, CharSequence text);

    void delete(int start, int end);

    void delete(int startLine, int columnOnStartLine, int endLine, int columnOnEndLine);

    void replace(int startLine, int columnOnStartLine, int endLine, int columnOnEndLine, CharSequence text);

    void replace(int startIndex, int endIndex, CharSequence text);

    Indexer getIndexer();

    Document subDocument(int startLine, int startColumn, int endLine, int endColumn);

    void addDocumentListener(DocumentListener listener);

    void removeDocumentListener(DocumentListener listener);

    interface DocumentListener {

        void onInsert(Document document, Position start, Position end, CharSequence insertedContent);

        void onDelete(Document document, Position start, Position end, CharSequence deletedContent);
    }

}
