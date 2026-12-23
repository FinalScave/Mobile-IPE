package com.rapid.api.lang.engine.baseModel;

import com.rapid.framework.vfs.VirtualFile;

import java.util.List;

public class DocumentContentChange {
    public VirtualFile virtualFile;
    public List<TextChange> textChanges;
    public String newText;

    public DocumentContentChange() {
    }

    public DocumentContentChange(VirtualFile virtualFile, List<TextChange> textChanges, String newText) {
        this.virtualFile = virtualFile;
        this.textChanges = textChanges;
        this.newText = newText;
    }
}
