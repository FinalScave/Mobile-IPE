package cn.tiecode.android.layout.property.editor;

import android.util.ArrayMap;

import java.util.Map;

import cn.tiecode.api.android.layout.editor.PropertyEditor;
import cn.tiecode.compiler.ide.TCViewEditableProperty;

/**
 * 属性编辑器注册表
 * @author Scave
 */
public class PropertyEditorRegistry {
    private final Map<String, PropertyEditor> editors = new ArrayMap<>();
    private PropertyEditor defaultEditor;

    public void registerEditor(String name, PropertyEditor editor) {
        editors.put(name, editor);
    }

    public PropertyEditor getEditor(String name) {
        PropertyEditor editor = editors.get(name);
        return editor == null ? defaultEditor : editor;
    }

    public PropertyEditor getEditor(TCViewEditableProperty property) {
        if (property == null) {
            return defaultEditor;
        }
        PropertyEditor editor = editors.get(property.type);
        if (editor == null) {
            editor = editors.get(property.name);
        }
        return editor == null ? defaultEditor : editor;
    }

    public void setDefaultEditor(PropertyEditor defaultEditor) {
        this.defaultEditor = defaultEditor;
    }
}
