package com.rapid.android.ui.widget.firework;

import android.content.Context;
import android.util.AttributeSet;

import com.qiplat.open.ui.util.DensityUtils;
import com.qiplat.open.ui.widget.firework.QiFireworkView;

import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.widget.CodeEditor;

public class SoraEditorFireworkView extends QiFireworkView {
    private CodeEditor bindTarget;
    private boolean isUnbind = false;

    public SoraEditorFireworkView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public SoraEditorFireworkView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SoraEditorFireworkView(Context context) {
        super(context);
    }

    public void bindEditor(CodeEditor editor) {
        this.bindTarget = editor;
        editor.subscribeEvent(ContentChangeEvent.class, (event, unsubscribe) -> {
            if (isUnbind) {
                unsubscribe.unsubscribe();
            }
            int line = event.getChangeStart().line;
            int column = event.getChangeStart().column;
            float x = editor.getCharOffsetX(line, column);
            float y = editor.getCharOffsetY(line, column) + DensityUtils.dipToPx(editor.getContext(), 100);
            play(x, y, event.getAction() == ContentChangeEvent.ACTION_INSERT ? 1 : -1);
        });
    }

    public void unbindEditor(){
        bindTarget = null;
        isUnbind = true;
    }
}
