package com.rapid.api.component.designer.property;

import android.util.ArrayMap;

import com.rapid.api.component.designer.element.Element;

import java.util.Map;

public class DiverseEditor implements Editor {
    private Map<Property, Editor> editorMap = new ArrayMap<>();
    private Editor defaultEditor;

    @Override
    public void editProperty(Element element, Property property, Callback callback) {
        Editor editor = editorMap.get(property);
        if (editor == null) {
            editor = defaultEditor;
        }
        editor.editProperty(element, property, callback);
    }

    public void setDefaultEditor(Editor defaultEditor) {
        this.defaultEditor = defaultEditor;
    }

    public void registerEditor(Property property, Editor editor) {
        editorMap.put(property, editor);
    }
}
