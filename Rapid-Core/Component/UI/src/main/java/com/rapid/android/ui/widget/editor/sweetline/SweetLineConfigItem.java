package com.rapid.android.ui.widget.editor.sweetline;

public final class SweetLineConfigItem {
    public final String[] styleNames;
    public final boolean bold;
    public final boolean italic;

    public SweetLineConfigItem(String... styleNames) {
        this(false, false, styleNames);
    }

    public SweetLineConfigItem(boolean bold, boolean italic, String... styleNames) {
        this.bold = bold;
        this.italic = italic;
        this.styleNames = styleNames;
    }
}
