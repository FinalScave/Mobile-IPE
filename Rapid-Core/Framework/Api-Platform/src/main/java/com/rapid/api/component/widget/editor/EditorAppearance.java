package com.rapid.api.component.widget.editor;

import android.graphics.Typeface;

import com.rapid.util.file.FileUtils;
import com.rapid.util.function.Copyable;

public class EditorAppearance implements Copyable<EditorAppearance> {
    public String fontPath;
    public float lineSpacing;

    public EditorAppearance() {
    }

    public EditorAppearance(String fontPath, float lineSpacing) {
        this.fontPath = fontPath;
        this.lineSpacing = lineSpacing;
    }

    public String getFontName() {
        if (fontPath == null) {
            return null;
        }
        return FileUtils.getFileName(fontPath);
    }

    public Typeface getTypeface() {
        if (fontPath == null) {
            return null;
        }
        return Typeface.createFromFile(fontPath);
    }

    @Override
    public EditorAppearance copy() {
        return new EditorAppearance(fontPath, lineSpacing);
    }
}
