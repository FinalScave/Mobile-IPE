package com.rapid.api.lang.engine.completion;

import java.util.List;

import com.rapid.api.lang.engine.baseModel.MarkupContent;
import com.rapid.api.lang.engine.baseModel.TextEdit;

/**
 * 代码提示项参数模型
 * @author Scave
 */
public class CompletionItem {
    /**
     * 代码提示项符号类型
     * @see CompletionItemKind
     */
    public int kind;
    /**
     * 显示的label内容
     */
    public String label;
    /**
     * 详细内容
     */
    public String detail;
    /**
     * 文档
     */
    public MarkupContent documentation;
    /**
     * 是否已废弃
     */
    public boolean deprecated;
    /**
     * 是否预选择
     */
    public boolean preselect;
    /**
     * 用于排序的文本
     */
    public String sortText;
    /**
     * 实际要插入的文本内容
     */
    public String insertText;
    public int insertTextFormat = InsertTextFormat.PLAINTEXT;
    /**
     * 要进行的文本修改
     */
    public TextEdit textEdit;
    /**
     * 额外要进行的文本修改
     */
    public List<TextEdit> additionalTextEdits;
    /**
     * 符号名称，用于分析代码提示项使用频率
     */
    public String symbolName;
    public CompletionData data;
}