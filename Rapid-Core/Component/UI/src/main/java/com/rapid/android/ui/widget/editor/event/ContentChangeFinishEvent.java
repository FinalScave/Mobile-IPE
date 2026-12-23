package com.rapid.android.ui.widget.editor.event;

import androidx.annotation.NonNull;

import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.widget.CodeEditor;

/**
 * Event dispatched after a content change is committed.
 */
public class ContentChangeFinishEvent extends ContentChangeEvent {

    public ContentChangeFinishEvent(@NonNull CodeEditor editor, int action, @NonNull CharPosition changeStart, @NonNull CharPosition changeEnd, @NonNull CharSequence textChanged) {
        super(editor, action, changeStart, changeEnd, textChanged, false);
    }
}
