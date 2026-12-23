/*
 * Copyright (C) 2024 Qiplat Team All rights reserved.
 *
 *     This program is partially open-source software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.rapid.api.lang.engine.highlight.token;

import com.rapid.api.lang.engine.highlight.LanguageWords;
import com.rapid.api.lang.util.TrieTree;

import java.util.Arrays;
import java.util.Map;

/**
 * @author Scave
 */
public class Tokenizer {

    private final static TrieTree<Integer> keywords = new TrieTree<>();
    private final static TrieTree<Integer> operators = new TrieTree<>();
    private char[] lineComStart;
    private char[] longComStart;
    private char[] longComEnd;

    private CharSequence source;
    protected int bufferLen;
    private int line;
    private int column;
    private int index;
    protected int offset;
    protected int length;
    private int token;
    private boolean lcCal;

    public Tokenizer(CharSequence source) {
        if (source == null) {
            throw new IllegalArgumentException("source can not be null!");
        }
        this.source = source;
        this.bufferLen = source.length();
    }

    /**
     * 初始化语言词语集
     *
     * @param words LanguageWords实例
     */
    public void setupLanguageWords(LanguageWords words) {
        this.lineComStart = words.getLineCommentStart();
        this.longComStart = words.getLongCommentStart();
        this.longComEnd = words.getLongCommentEnd();
        Map<String, Integer> map = words.getKeywordsMap();
        for (String s : map.keySet()) {
            keywords.put(s, map.get(s));
        }
        Map<String, Integer> map2 = words.getOperatorMap();
        for (String s : map2.keySet()) {
            operators.put(s, map2.get(s));
        }
    }

    public void setCalculateLineColumn(boolean cal) {
        this.lcCal = cal;
    }

    public void pushback(int length) {
        if (length > length()) {
            throw new IllegalArgumentException("pushBack length too large");
        }
        this.length -= length;
    }

    public String text() {
        return source.subSequence(offset, offset + length).toString();
    }

    public int length() {
        return length;
    }

    public int line() {
        return line;
    }

    public int column() {
        return column;
    }

    public int index() {
        return index;
    }

    public int token() {
        return token;
    }

    public int nextToken() {
        if (lcCal) {
            boolean r = false;
            for (int i = offset; i < offset + length; i++) {
                char ch = charAt(i);
                if (ch == '\r') {
                    r = true;
                    line++;
                    column = 0;
                } else if (ch == '\n') {
                    if (r) {
                        r = false;
                        continue;
                    }
                    line++;
                    column = 0;
                } else {
                    r = false;
                    column++;
                }
            }
        }
        index = index + length;
        offset = offset + length;
        if (offset >= bufferLen) {
            return Token.EOF;
        }
        char ch = source.charAt(offset);
        length = 1;
        if (ch == '\n') {
            return Token.NEWLINE;
        } else if (ch == '\r') {
            scanNewline();
            return Token.NEWLINE;
        } else if (isWhitespace(ch)) {
            char chLocal;
            while (offset + length < bufferLen && isWhitespace(chLocal = charAt(offset + length))) {
                if (chLocal == '\r' || chLocal == '\n') {
                    break;
                }
                length++;
            }
            return Token.WHITESPACE;
        } else {
            if (isIdentifierStart(ch)) {
                int token = scanIdentifier(ch);
                return token;
            }
            if (isPrimeDigit(ch)) {
                return scanNumber();
            }
            //扫描符号
            if (longComStart[0] == ch) {
                return scanLongComment();
            } else if (lineComStart[0] == ch) {
                return scanLineComment();
            } else if (ch == '\'') {
                scanCharLiteral();
                return Token.CHARACTER_LITERAL;
            } else if (ch == '\"') {
                scanStringLiteral();
                return Token.STRING;
            } else {
                return scanOperator(ch);
            }
        }
    }

    protected final void throwIfNeeded() {
        if (offset + length == bufferLen) {
            throw new RuntimeException("Token too long");
        }
    }

    protected void scanNewline() {
        if (offset + length < bufferLen && charAt(offset + length) == '\n') {
            length++;
        }
    }

    protected int scanOperator(char ch) {
        TrieTree.Node<Integer> n = operators.root.map.get(ch);
        if (n != null && n.token != null) {
            return n.token;
        }
        while (offset + length < bufferLen) {
            ch = charAt(offset + length);
            length++;
            n = (n == null) ? null : n.map.get(ch);
        }
        return n == null ? Token.UNKNOWN : (n.token == null ? Token.UNKNOWN : n.token);
    }

    protected int scanIdentifier(char ch) {
        TrieTree.Node<Integer> n = keywords.root.map.get(ch);
        while (offset + length < bufferLen && isIdentifierPart(ch = charAt(offset + length))) {
            length++;
            n = n == null ? null : n.map.get(ch);
        }
        return n == null ? Token.IDENTIFIER : (n.token == null ? Token.IDENTIFIER : n.token);
    }

    protected void scanTrans() {
        throwIfNeeded();
        char ch = charAt();
        if (ch == '\\' || ch == 't' || ch == 'f' || ch == 'n' || ch == 'r' || ch == '0' || ch == '\"' || ch == '\''
                || ch == 'b') {
            length++;
        } else if (ch == 'u') {
            length++;
            for (int i = 0; i < 4; i++) {
                throwIfNeeded();
                if (!isDigit(charAt(offset + length))) {
                    return;
                }
                length++;
            }
        }
    }

    protected void scanStringLiteral() {
        throwIfNeeded();
        char ch;
        while (offset + length < bufferLen && (ch = charAt(offset + length)) != '\"') {
            if (ch == '\\') {
                length++;
                scanTrans();
            } else {
                if (ch == '\n') {
                    return;
                }
                length++;
                throwIfNeeded();
            }
        }
        if (offset + length != bufferLen) {
            length++;
        }
    }

    protected int scanLongComment() {
        if (offset + length == bufferLen) {
            return scanOperator(charAt());
        }
        char curr;
        for (int i = 1; i < longComStart.length; i++) {
            if (offset + length < bufferLen) {
                curr = charAt();
                //System.out.printf("curr: %c, longComStart: %c\n", curr, longComStart[i]);
                if (longComStart[i] != curr) {
                    pushback(i);
                    char ch = charAt();
                    //System.out.printf("--long-pushback: %d, ch: %c\n", (i), ch);
                    if (ch == lineComStart[0]) {
                        return scanLineComment();
                    }
                    return scanOperator(ch);
                }
                length++;
            }
        }
        while (offset + length < bufferLen) {
            curr = charAt();
            if (curr == longComEnd[0]) {
                for (int i = 0, len = longComEnd.length; i < len; i++) {
                    char c = longComEnd[i];
                    curr = charAt();
                    //System.out.printf("curr: %c, longComEnd: %c\n", curr, longComEnd[i]);
                    length++;
                    if (curr != c) {
                        pushback(i + 1);
                        //System.out.printf("--long-end-pushback: %d, ch: %c\n", (i + 1), charAt());
                        return scanOperator(charAt());
                    }
                }
                break;
            }
            if (offset + length != bufferLen) {
                length++;
            }
        }
        return Token.COMMENT;
    }

    protected int scanLineComment() {
        if (offset + length == bufferLen) {
            return scanOperator(charAt());
        }
        char curr;
        for (int i = 1; i < lineComStart.length; i++) {
            if (offset + length < bufferLen) {
                curr = charAt();
                if (lineComStart[i] != curr) {
                    pushback(i);
                    return scanOperator(charAt());
                }
                length++;
            }
        }
        while (offset + length < bufferLen && charAt() != '\n') {
            length++;
        }
        return Token.COMMENT;
    }

    protected void scanCharLiteral() {
        throwIfNeeded();
        char ch;
        while (offset + length < bufferLen && (ch = charAt(offset + length)) != '\'') {
            if (ch == '\\') {
                length++;
                scanTrans();
            } else {
                if (ch == '\n') {
                    return;
                }
                length++;
                throwIfNeeded();
            }
        }
        if (offset + length != bufferLen) {
            length++;
        }
    }

    protected int scanNumber() {
        if (offset + length == bufferLen) {
            return Token.INTEGER_LITERAL;
        }
        boolean flag = false;
        char ch = charAt(offset);
        if (ch == '0') {
            if (charAt() == 'x') {
                length++;
            }
            flag = true;
        }
        while (offset + length < bufferLen && isDigit(charAt())) {
            length++;
        }
        if (offset + length == bufferLen) {
            return Token.INTEGER_LITERAL;
        }
        ch = charAt();
        if (ch == '.') {
            if (flag) {
                return Token.INTEGER_LITERAL;
            }
            if (offset + length + 1 == bufferLen) {
                return Token.INTEGER_LITERAL;
            }
            length++;
            throwIfNeeded();
            while (offset + length < bufferLen && isDigit(charAt())) {
                length++;
            }
            if (offset + length == bufferLen) {
                return Token.FLOATING_POINT_LITERAL;
            }
            ch = charAt();
            if (ch == 'e' || ch == 'E') {
                length++;
                throwIfNeeded();
                if (charAt() == '-' || charAt() == '+') {
                    length++;
                    throwIfNeeded();
                }
                while (offset + length < bufferLen && isPrimeDigit(charAt())) {
                    length++;
                }
                if (offset + length == bufferLen) {
                    return Token.FLOATING_POINT_LITERAL;
                }
                ch = charAt();
            }
            if (ch == 'f' || ch == 'F' || ch == 'D'
                    || ch == 'd') {
                length++;
            }
            return Token.FLOATING_POINT_LITERAL;
        } else if (ch == 'l' || ch == 'L') {
            length++;
            return Token.INTEGER_LITERAL;
        } else if (ch == 'F' || ch == 'f' || ch == 'D'
                || ch == 'd') {
            length++;
            return Token.FLOATING_POINT_LITERAL;
        } else {
            return Token.INTEGER_LITERAL;
        }
    }

    public void reset(CharSequence source) {
        if (source == null) {
            throw new IllegalArgumentException();
        }
        this.source = source;
        line = 0;
        column = 0;
        length = 0;
        index = 0;
        offset = 0;
        token = Token.WHITESPACE;
        bufferLen = source.length();
    }

    private char charAt(int i) {
        return source.charAt(i);
    }

    private char charAt() {
        return source.charAt(offset + length);
    }

    private char charAtPre(int preLength) {
        return source.charAt(offset + length - preLength);
    }

    private boolean isIdentifierPart(char ch) {
        return MyCharacter.isJavaIdentifierPart(ch);
    }

    private boolean isIdentifierStart(char ch) {
        return MyCharacter.isJavaIdentifierStart(ch);
    }

    protected static boolean isDigit(char c) {
        return ((c >= '0' && c <= '9') || (c >= 'A' && c <= 'F') || (c >= 'a' && c <= 'f'));
    }

    protected static boolean isPrimeDigit(char c) {
        return (c >= '0' && c <= '9');
    }

    protected static boolean isWhitespace(char c) {
        return (c == '\t' || c == ' ' || c == '\f' || c == '\n' || c == '\r');
    }

    public static class MyCharacter {

        static {
            initMapInternal();
        }

        /**
         * Compressed bit set for isJavaIdentifierStart()
         */
        private static int[] bitsIsStart;

        /**
         * Compressed bit set for isJavaIdentifierPart()
         */
        private static int[] bitsIsPart;

        /**
         * Get bit in compressed bit set
         *
         * @param values   Compressed bit set
         * @param bitIndex Target index
         * @return Boolean value at the index
         */
        private static boolean get(int[] values, int bitIndex) {
            return ((values[bitIndex / 32] & (1 << (bitIndex % 32))) != 0);
        }

        /**
         * Make the given position's bit true
         *
         * @param values   Compressed bit set
         * @param bitIndex Index of bit
         */
        private static void set(int[] values, int bitIndex) {
            values[bitIndex / 32] |= (1 << (bitIndex % 32));
        }

        /**
         * Init maps
         *
         * @deprecated The class will be initialized automatically
         */
        @Deprecated
        public static void initMap() {
            // Empty
        }

        /**
         * Init maps
         */
        private static void initMapInternal() {
            if (bitsIsStart != null) {
                return;
            }
            bitsIsPart = new int[2048];
            bitsIsStart = new int[2048];
            Arrays.fill(bitsIsPart, 0);
            Arrays.fill(bitsIsStart, 0);
            for (int i = 0; i <= 65535; i++) {
                if (Character.isJavaIdentifierPart((char) i)) {
                    set(bitsIsPart, i);
                }
                if (Character.isJavaIdentifierStart((char) i)) {
                    set(bitsIsStart, i);
                }
            }
        }

        /**
         * @param key Character
         * @return Whether a identifier part
         * @see Character#isJavaIdentifierPart(char)
         */
        public static boolean isJavaIdentifierPart(int key) {
            return get(bitsIsPart, key);
        }

        /**
         * @param key Character
         * @return Whether a identifier start
         * @see Character#isJavaIdentifierStart(char)
         */
        public static boolean isJavaIdentifierStart(int key) {
            return get(bitsIsStart, key);
        }

    }
}
