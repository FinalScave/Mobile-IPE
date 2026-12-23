package com.rapid.framework.data.document;

/**
 * 文档内容索引器
 */
public interface Indexer {

    int getCharIndex(int line, int column);

    int getCharLine(int index);

    int getCharColumn(int index);

    Position getCharPosition(int index);

    void getCharPosition(int index, Position dest);

    Position getCharPosition(int line, int column);

    void getCharPosition(int line, int column, Position dest);
}
