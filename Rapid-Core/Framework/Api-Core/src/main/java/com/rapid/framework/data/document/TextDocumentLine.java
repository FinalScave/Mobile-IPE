package com.rapid.framework.data.document;

public class TextDocumentLine implements DocumentLine {

    public char[] value;

    public long timestamp;

    private int length;

    private LineSeparator lineSeparator;

    public TextDocumentLine() {
        this(true);
    }

    public TextDocumentLine(CharSequence text) {
        this(true);
        insert(0, text);
    }

    public TextDocumentLine(TextDocumentLine src) {
        this(src.length + 16);
        length = src.length;
        lineSeparator = src.lineSeparator;
        System.arraycopy(src.value, 0, value, 0, length);
    }

    public TextDocumentLine(int size) {
        length = 0;
        value = new char[size];
    }

    private TextDocumentLine(boolean initialize) {
        if (initialize) {
            length = 0;
            value = new char[32];
        }
    }

    private void checkIndex(int index) {
        if (index < 0 || index > length) {
            throw new StringIndexOutOfBoundsException("index = " + index + ", length = " + length);
        }
    }

    private void ensureCapacity(int capacity) {
        if (value.length < capacity) {
            int newLength = value.length * 2 < capacity ? capacity + 2 : value.length * 2;
            char[] newValue = new char[newLength];
            System.arraycopy(value, 0, newValue, 0, length);
            value = newValue;
        }
    }

    @Override
    public TextDocumentLine insert(int dstOffset, CharSequence s) {
        if (s == null)
            s = "null";
        return this.insert(dstOffset, s, 0, s.length());
    }


    @Override
    public TextDocumentLine insert(int dstOffset, CharSequence s,
                                   int start, int end) {
        if (s == null)
            s = "null";
        if ((dstOffset < 0) || (dstOffset > this.length()))
            throw new IndexOutOfBoundsException("dstOffset " + dstOffset);
        if ((start < 0) || (end < 0) || (start > end) || (end > s.length()))
            throw new IndexOutOfBoundsException(
                    "start " + start + ", end " + end + ", s.length() "
                            + s.length());
        int len = end - start;
        ensureCapacity(length + len);
        System.arraycopy(value, dstOffset, value, dstOffset + len,
                length - dstOffset);
        for (int i = start; i < end; i++) {
            char ch = s.charAt(i);
            value[dstOffset++] = ch;
        }
        length += len;
        return this;
    }

    @Override
    public TextDocumentLine insert(int offset, char c) {
        ensureCapacity(length + 1);
        if (offset < length) {
            System.arraycopy(value, offset, value, offset + 1, length - offset);
        }
        value[offset] = c;
        length += 1;
        return this;
    }

    @Override
    public TextDocumentLine delete(int start, int end) {
        if (start < 0)
            throw new StringIndexOutOfBoundsException(start);
        if (end > length)
            end = length;
        if (start > end)
            throw new StringIndexOutOfBoundsException();
        int len = end - start;
        if (len > 0) {
            System.arraycopy(value, start + len, value, start, length - end);
            length -= len;
        }
        return this;
    }

    @Override
    public TextDocumentLine append(CharSequence text) {
        return this.insert(length, text);
    }

    @Override
    public int length() {
        return length;
    }

    @Override
    public char charAt(int index) {
        // checkIndex(index);
        if (index >= length) {
            LineSeparator separator = getLineSeparator();
            return separator.getLength() > 0 ? getLineSeparator().getContent().charAt(index - length) : '\n';
        }
        return value[index];
    }

    @Override
    public TextDocumentLine subSequence(int start, int end) {
        checkIndex(start);
        checkIndex(end);
        if (end < start) {
            throw new StringIndexOutOfBoundsException("start is bigger than end");
        }
        char[] newValue = new char[end - start + 16];
        System.arraycopy(value, start, newValue, 0, end - start);
        TextDocumentLine res = new TextDocumentLine(false);
        res.value = newValue;
        res.length = end - start;
        return res;
    }

    /**
     * A quick method to append itself to a StringBuilder
     */
    @Override
    public void appendTo(StringBuilder sb) {
        sb.append(value, 0, length);
    }

    @Override
    public String toString() {
        return new String(value, 0, length);
    }

    @Override
    public String toStringWithNewline() {
        if (value.length == length) {
            ensureCapacity(length + 1);
        }
        value[length] = '\n';
        return new String(value, 0, length + 1);
    }

    @Override
    public char[] getRawData() {
        return value;
    }

    @Override
    public void getChars(int srcBegin, int srcEnd, char[] dst, int dstBegin) {
        if (srcBegin < 0)
            throw new StringIndexOutOfBoundsException(srcBegin);
        if ((srcEnd < 0) || (srcEnd > length))
            throw new StringIndexOutOfBoundsException(srcEnd);
        if (srcBegin > srcEnd)
            throw new StringIndexOutOfBoundsException("srcBegin > srcEnd");
        System.arraycopy(value, srcBegin, dst, dstBegin, srcEnd - srcBegin);
    }

    @Override
    public void setLineSeparator(LineSeparator separator) {
        this.lineSeparator = separator;
    }

    @Override
    public LineSeparator getLineSeparator() {
        if (lineSeparator == null) {
            return LineSeparator.NONE;
        }
        return lineSeparator;
    }
}
