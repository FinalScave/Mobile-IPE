package com.qiplat.develop.framework.domain.editor.location;

import com.rapid.android.ui.widget.editor.QiCodeEditor;
import com.rapid.framework.data.document.Location;

public interface LocationContentProvider {
    String provideText(Location location);
    void provideHighlight(QiCodeEditor codeEditor);
}