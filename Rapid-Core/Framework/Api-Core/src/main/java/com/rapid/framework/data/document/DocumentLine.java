package com.rapid.framework.data.document;

public interface DocumentLine extends CharSequence {
    DocumentLine insert(int dstOffset, CharSequence s);

    DocumentLine insert(int dstOffset, CharSequence s, int start, int end);

    DocumentLine insert(int offset, char c);

    DocumentLine delete(int start, int end);

    DocumentLine append(CharSequence text);

    @Override
    int length();

    @Override
    char charAt(int index);

    @Override
    DocumentLine subSequence(int start, int end);

    void appendTo(StringBuilder sb);

    @Override
    String toString();

    String toStringWithNewline();

    char[] getRawData();

    void getChars(int srcBegin, int srcEnd, char[] dst, int dstBegin);

    void setLineSeparator(LineSeparator separator);

    LineSeparator getLineSeparator();
}
