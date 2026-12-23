package com.rapid.android.ui.widget.editor.panel;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.text.Html;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.PopupWindow;

import com.rapid.api.lang.engine.lint.Diagnostic;
import com.rapid.android.ui.R;
import com.qiplat.open.ui.module.text.QiTextView;
import com.rapid.android.ui.widget.editor.QiCodeEditor;
import com.qiplat.open.ui.util.DensityUtils;

import java.util.List;

import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;
import com.rapid.api.lang.engine.hover.MarkedString;
import com.rapid.api.lang.engine.signature.ParameterInfo;
import com.rapid.api.lang.engine.signature.SignatureHelp;
import com.rapid.api.lang.engine.signature.SignatureInfo;

/**
 * Signature Window
 * @author Scave
 */
public class DocumentPanel extends PopupWindow {
    private final Context context;
    private final QiCodeEditor editor;
    private View rootView;
    private QiTextView contentView;
    private final int maxWidth;
    private final int maxHeight;

    private final static int CHAR_WIDTH = 16;
    private final static String COMMENT_COLOR = "${commentColor}";
    private final static String KEYWORD_COLOR = "${keywordColor}";
    private final static String CLASS_COLOR = "${classColor}";
    private final static String METHOD_COLOR = "${methodColor}";
    private final static String VARIABLE_COLOR = "${variableColor}";

    public DocumentPanel(QiCodeEditor editor) {
        super(editor.getContext());
        this.context = editor.getContext();
        this.editor = editor;
        this.maxWidth = (int) (DensityUtils.getDeviceWidthPX(context) * 0.8);
        this.maxHeight = (int) (DensityUtils.dipToPx(context, 280));
        initViews();
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void initViews() {
        setOutsideTouchable(true);
        setBackgroundDrawable(context.getDrawable(R.drawable.bac_editor_diagnostic));
        setElevation(DensityUtils.dipToPx(context, 4));
        rootView = LayoutInflater.from(context).inflate(R.layout.editor_document_panel, null);
        setContentView(rootView);
        this.contentView = rootView.findViewById(R.id.editor_signature_content);
    }

    public void setTypeface(Typeface typeface) {
        contentView.setTypeface(typeface);
    }

    public void showDiagnostics(List<Diagnostic> diagnostics, int line, int column) {
        String text = diagnostics.get(0).message;
        int width = DensityUtils.dipToPx(context, CHAR_WIDTH * text.length());
        width = Math.min(maxWidth, width);
        setWidth(width);
        contentView.setText(text);
        int charOffsetX = (int) editor.getCharOffsetX(line, column);
        int charOffsetY = (int) editor.getCharOffsetY(line, column);
        /*int w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        root.measure(w, h);
        int height = root.getMeasuredHeight();
        setHeight(Math.min(height, maxHeight));*/
        super.showAtLocation(editor, Gravity.START | Gravity.TOP, charOffsetX, charOffsetY);
    }

    public void showHover(List<MarkedString> contents, int line, int column) {
        setWidth(maxWidth);
        String commentColor = String.valueOf(editor.getColorScheme().getColor(EditorColorScheme.COMMENT));
        String keywordColor = String.valueOf(editor.getColorScheme().getColor(EditorColorScheme.KEYWORD));
        String classColor = String.valueOf(editor.getColorScheme().getColor(EditorColorScheme.CLASS));
        String methodColor = String.valueOf(editor.getColorScheme().getColor(EditorColorScheme.FUNCTION));
        String variableColor = String.valueOf(editor.getColorScheme().getColor(EditorColorScheme.VARIABLE));
        String html = contents.get(0).value.replace(COMMENT_COLOR, commentColor);
        html = html.replace(KEYWORD_COLOR, keywordColor);
        html = html.replace(CLASS_COLOR, classColor);
        html = html.replace(METHOD_COLOR, methodColor);
        html = html.replace(VARIABLE_COLOR, variableColor);
        html = html.replace("\n", "<br>");
        for (int i = 1; i < contents.size(); i++) {
            html += "<br>";
            html += contents.get(i).value
                    .replace("\n", "<br>")
                    .replace(COMMENT_COLOR, commentColor)
                    .replace(KEYWORD_COLOR, keywordColor)
                    .replace(CLASS_COLOR, classColor)
                    .replace(METHOD_COLOR, methodColor)
                    .replace(VARIABLE_COLOR, variableColor);
        }
        contentView.setText(Html.fromHtml(html));
        /*int w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        rootView.measure(w, h);
        int height = rootView.getMeasuredHeight();
        setHeight(Math.min(height, maxHeight));*/
        super.showAtLocation(editor, Gravity.LEFT | Gravity.TOP,
                (int) editor.getCharOffsetX(line, column),
                (int) editor.getCharOffsetY(line, column));
    }

    public void showSignatureHelp(SignatureHelp help, int line, int column) {
        if (help.signatures.size() == 0 || help.activeSignature < 0) {
            return;
        }
        setWidth(maxWidth);
        contentView.setText(asSpannedText(help));
        super.showAtLocation(editor, Gravity.LEFT | Gravity.TOP,
                (int) editor.getCharOffsetX(line, column),
                (int) editor.getCharOffsetY(line, column));
    }

    private CharSequence asSpannedText(SignatureHelp help) {
        int keywordColor = editor.getColorScheme().getColor(EditorColorScheme.KEYWORD);
        StringBuilder html = new StringBuilder();
        SignatureInfo activeInfo = help.signatures.get(help.activeSignature);
        html.append(activeInfo.label);
        if (activeInfo.parameters != null) {
            List<ParameterInfo> parameters = activeInfo.parameters;
            ParameterInfo parameter = parameters.get(help.activeParameter);
            int index = activeInfo.label.indexOf(parameter.label);
            if (index >= 0) {
                // TODO: 加粗显示活跃参数区域
            }
        }
        return html.toString();
    }
}