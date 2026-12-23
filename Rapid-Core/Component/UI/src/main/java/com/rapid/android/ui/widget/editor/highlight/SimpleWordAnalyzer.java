package com.rapid.android.ui.widget.editor.highlight;

import com.rapid.android.ui.widget.editor.model.QiCodeBlock;

import io.github.rosemoe.sora.lang.analysis.SimpleAnalyzeManager;
import io.github.rosemoe.sora.lang.styling.CodeBlock;
import io.github.rosemoe.sora.lang.styling.MappedSpans;
import io.github.rosemoe.sora.lang.styling.Spans;
import io.github.rosemoe.sora.lang.styling.Styles;
import io.github.rosemoe.sora.lang.styling.TextStyle;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;
import com.rapid.api.lang.engine.highlight.LanguageWords;
import com.rapid.api.lang.engine.highlight.token.Token;
import com.rapid.api.lang.engine.highlight.token.Tokenizer;
import com.rapid.api.lang.engine.symbol.SymbolKind;

/**
 * 基础高亮分析器
 *
 * @author Scave
 * @implNote 在使用之前需设置LanguageWords {@link #setupLanguageWords(LanguageWords)}
 */
public abstract class SimpleWordAnalyzer extends SimpleAnalyzeManager<Void> {

    private final static int NOT_IN_COMMENT = 0;
    private final static int IN_LINE_COMMENT = 1;
    private final static int IN_LONG_COMMENT = 2;

    private LanguageWords words;

    private Tokenizer tokenizer;
    private Spans spans;
    private Styles styles;

    /**
     * 当前行
     */
    public int line = 0;
    /**
     * 当前列
     */
    public int column;

    /**
     * 设置语言单词
     *
     * @param words LanguageWords实例
     */
    public void setupLanguageWords(LanguageWords words) {
        this.words = words;
    }

    /**
     * 换行
     */
    public abstract void newLine();

    /**
     * 空格
     */
    public abstract void whenWhiteSpace(int length);

    /**
     * 分析到关键词
     *
     * @param token 关键词类型
     */
    public abstract void whenKeyword(int token);

    /**
     * 分析到某符号
     *
     * @param token 符号类型
     */
    public abstract void whenOperator(int token);

    /**
     * 分析到某个标识符
     *
     * @param preKind  上一个标识符所被标记的类型
     * @param preToken 上一个Token
     * @param preText  上一个标识符文本
     * @param currText 当前标识符文本
     * @return 返回该标识符欲标记的类型 {@link SymbolKind}
     */
    public abstract int whenIdentifier(int preKind, int preToken, String preText, String currText);

    /**
     * 添加代码块区域
     *
     * @param startLine   开始行
     * @param startColumn 开始列
     * @param endLine     结束行
     * @param endColumn   结束列
     */
    public void computeCodeBlock(int startLine, int startColumn, int endLine, int endColumn) {
        styles.addCodeBlock(new QiCodeBlock(startLine, startColumn, endLine, endColumn));
    }

    /**
     * 添加代码块区域
     *
     * @param block CodeBlock实例
     */
    public void computeCodeBlock(CodeBlock block) {
        styles.addCodeBlock(block);
    }

    @Override
    protected Styles analyze(StringBuilder text, Delegate<Void> delegate) {
        MappedSpans.Builder builder = new MappedSpans.Builder();
        spans = builder.build();
        styles = new Styles(spans, true);
        this.tokenizer = new Tokenizer(text);
        tokenizer.setCalculateLineColumn(true);
        tokenizer.setupLanguageWords(words);
        int token;
        int preToken = Token.EOF;
        int kind;
        int preKind = SymbolKind.NULL;
        String preText = null;
        String currText;
        while ((token = tokenizer.nextToken()) != Token.EOF) {
            currText = tokenizer.text();
            line = tokenizer.line();
            column = tokenizer.column();
            switch (token) {
                case Token.INTEGER_LITERAL:
                case Token.FLOATING_POINT_LITERAL:
                    builder.addIfNeeded(line, column, StyleMaker.forLiteral());
                    kind = SymbolKind.NUMBER;
                    break;
                case Token.STRING:
                case Token.CHARACTER_LITERAL:
                    builder.addIfNeeded(line, column, StyleMaker.forString());
                    kind = SymbolKind.STRING;
                    break;
                case Token.NEWLINE:
                    newLine();
                    builder.addIfNeeded(line, column, StyleMaker.forText());
                    kind = SymbolKind.WHITE_SPACE;
                    break;
                case Token.WHITESPACE:
                    whenWhiteSpace(tokenizer.length());
                    builder.addIfNeeded(line, column, StyleMaker.forText());
                    kind = SymbolKind.WHITE_SPACE;
                    break;
                case Token.COMMENT:
                    builder.addIfNeeded(line, column, StyleMaker.forComment());
                    kind = SymbolKind.COMMENT;
                    break;
                default:
                    if (words.hasKeyword(token)) {
                        whenKeyword(token);
                        builder.addIfNeeded(line, column, StyleMaker.forKeyword());
                        kind = SymbolKind.KEYWORD;
                    } else if (words.hasOperator(token)) {
                        whenOperator(token);
                        builder.addIfNeeded(line, column, StyleMaker.forOperator());
                        kind = SymbolKind.OPERATOR;
                    } else if (token == Token.IDENTIFIER) {
                        kind = whenIdentifier(preKind, preToken, preText, currText);
                        builder.addIfNeeded(line, column, makeStyle(kind));
                    } else {
                        builder.addIfNeeded(line, column, StyleMaker.forText());
                        kind = SymbolKind.UNKNWON;
                    }
                    break;
            }
            if (token != Token.WHITESPACE && token != Token.NEWLINE) {
                preKind = kind;
                preText = currText;
                preToken = token;
            }
        }
        builder.determine(line);
        return styles;
    }

    private long makeStyle(int kind) {
        switch (kind) {
            case SymbolKind.NAMESPACE:
            case SymbolKind.CLASS:
            case SymbolKind.ENUM:
                return TextStyle.makeStyle(EditorColorScheme.CLASS);
            case SymbolKind.PACKAGE:
                return TextStyle.makeStyle(EditorColorScheme.MACRO);
            case SymbolKind.INTERFACE:
                return TextStyle.makeStyle(EditorColorScheme.INTERFACE);
            case SymbolKind.STRUCT:
                return TextStyle.makeStyle(EditorColorScheme.STRUCT);
            case SymbolKind.METHOD:
            case SymbolKind.FUNCTION:
            case SymbolKind.CONSTRUCTOR:
            case SymbolKind.EVENT:
            case SymbolKind.PROPERTY:
                return TextStyle.makeStyle(EditorColorScheme.FUNCTION);
            case SymbolKind.FIELD:
            case SymbolKind.ENUM_MEMBER:
            case SymbolKind.VARIABLE:
            case SymbolKind.CONSTANT:
            case SymbolKind.TYPE_PARAMETER:
                return TextStyle.makeStyle(EditorColorScheme.FIELD);
            default:
                return TextStyle.makeStyle(EditorColorScheme.TEXT_NORMAL);
        }
    }
}
