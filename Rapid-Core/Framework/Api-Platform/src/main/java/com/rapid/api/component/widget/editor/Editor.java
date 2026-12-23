package com.rapid.api.component.widget.editor;

import android.view.View;

import com.rapid.api.component.widget.window.Editable;
import com.rapid.api.component.widget.window.Replaceable;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.lang.Language;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.api.lang.engine.highlight.DocumentHighlight;
import com.rapid.api.lang.engine.hover.Hover;
import com.rapid.api.lang.engine.lint.Diagnostic;
import com.rapid.api.lang.engine.signature.SignatureHelp;
import com.rapid.api.lang.engine.symbol.DocumentSymbol;
import com.rapid.framework.data.document.Position;

import java.io.File;
import java.util.List;

/**
 * 代码编辑器接口
 *
 * @author Scave
 */
public interface Editor extends Window, Editable, Replaceable {
    String COMPLETION_PARTIAL = "partial";
    String COMPLETION_URI = "uri";
    String COMPLETION_TRIGGER_CHAR = "triggerChar";

    /**
     * 设置编辑器主题
     *
     * @param theme 编辑器主题
     */
    void setTheme(EditorTheme theme);

    /**
     * 获取文本内容
     *
     * @return 字符串
     */
    CharSequence getText();

    /**
     * 通过加载文件内容设置编辑器文本
     *
     * @param file 文件对象
     */
    void setTextFromFile(File file);

    /**
     * 设置编辑器文本
     *
     * @param text 字符串
     */
    void setText(CharSequence text);

    /**
     * 是否选中
     */
    boolean isSelected();

    /**
     * 获取选中的文本
     */
    CharSequence getSelectedText();

    /**
     * 设置是否可编辑
     */
    void setEditable(boolean editable);

    /**
     * 全选
     */
    void selectAll();

    /**
     * 复制文本
     */
    void copyText();

    /**
     * 剪切文本
     */
    void cutText();

    /**
     * 设置语言
     */
    void setLanguage(Language language);

    /**
     * 获取语言
     */
    Language getLanguage();

    /**
     * 获取内容版本号
     */
    int getContentVersion();

    /**
     * 获取当前位置信息
     */
    Position getCursorPosition();

    /**
     * 获取当前文档位置信息
     */
    DocumentPosition getCursorDocumentPosition();

    /**
     * 获取当前文档位置区间信息
     */
    DocumentRange getCursorDocumentRange();

    /**
     * 获取光标处诊断信息
     */
    List<Diagnostic> queryCursorDiagnostics();

    /**
     * 显示即时灵感按钮
     */
    void showInspiration();

    /**
     * 设置即时灵感按钮事件
     */
    void setInspirationListener(View.OnClickListener listener);

    /**
     * 显示Hover
     */
    void showHover(Hover hover);

    /**
     * 显示方法签名帮助
     */
    void showSignatureHelp(SignatureHelp signature);

    /**
     * 显示诊断信息
     */
    void showDiagnostics(List<Diagnostic> diagnostics);

    /**
     * 显示超链接
     */
    void showDocumentLinks(List<DocumentSymbol> links);

    /**
     * 隐藏所有面板
     */
    void hidePanels();

    /**
     * 设置是否禁用面板
     * @param disabled 是否禁用
     */
    void setDisablePanels(boolean disabled);

    /**
     * 执行文本编辑
     *
     * @param edits 文本编辑集
     */
    void doTextEdits(List<TextEdit> edits);

    /**
     * 高亮指定内容
     */
    void highlights(List<DocumentHighlight> highlights);

    /**
     * 隐藏输入法
     */
    void hideSoftInput();
}
