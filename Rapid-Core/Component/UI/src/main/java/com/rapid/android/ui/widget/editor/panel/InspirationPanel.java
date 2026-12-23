package com.rapid.android.ui.widget.editor.panel;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;

import com.rapid.android.ui.R;
import com.rapid.android.ui.widget.editor.QiCodeEditor;
import com.qiplat.open.ui.util.DensityUtils;

/**
 * 小灯泡面板
 * @author Scave
 */
public class InspirationPanel extends PopupWindow {
    private static int WIDTH;

    private final Context context;
    private final QiCodeEditor editor;
    private ViewGroup rootView;

    public InspirationPanel(QiCodeEditor editor) {
        super(editor.getContext());
        this.context = editor.getContext();
        this.editor = editor;
        WIDTH = DensityUtils.dipToPx(context, 36);
        initViews();
    }

    private void initViews() {
        setOutsideTouchable(true);
        setBackgroundDrawable(null);
        this.rootView = (ViewGroup) LayoutInflater.from(context).inflate(R.layout.editor_tool_panel, null);
        setContentView(rootView);
    }

    public void setInspirationListener(View.OnClickListener listener) {
        rootView.setOnClickListener(listener);
    }

    public void show(int line, int column) {
        setWidth(WIDTH);
        int x = (int) editor.getCharOffsetX(line, column);
        int y = (int) editor.getCharOffsetY(line, column);
        y += DensityUtils.dipToPx(context, 60);
        super.showAtLocation(editor, Gravity.START | Gravity.TOP, x, y);
    }
}
