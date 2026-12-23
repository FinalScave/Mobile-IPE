package com.rapid.api.lang.engine.baseModel;

import com.rapid.framework.vfs.VirtualFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The class for storing the information of a workspace edition
 * @author Scave
 */
public class WorkspaceEdit {

    /**
     * The map of URI to TextEdit
     * The file corresponding to a URI may have multiple text edition changes
     */
    public Map<VirtualFile, List<TextEdit>> changes = new HashMap<>();

    public void addChange(VirtualFile virtualFile, List<TextEdit> textEditList) {
        if (changes.containsKey(virtualFile)) {
            List<TextEdit> tmp = changes.get(virtualFile);
            if (tmp != null) {
                tmp.addAll(textEditList);
            }
        } else {
            changes.put(virtualFile, textEditList);
        }
    }

    public void addChange(VirtualFile virtualFile, TextEdit textEdit) {
        if (changes.containsKey(virtualFile)) {
            List<TextEdit> tmp = changes.get(virtualFile);
            if (tmp != null) {
                tmp.add(textEdit);
            }
        } else {
            List<TextEdit> tmp = new ArrayList<>();
            tmp.add(textEdit);
            changes.put(virtualFile, tmp);
        }
    }
}
