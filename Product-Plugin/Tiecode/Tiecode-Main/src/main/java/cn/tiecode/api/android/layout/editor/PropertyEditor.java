package cn.tiecode.api.android.layout.editor;

import android.content.Context;

import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 属性编辑器
 * @author Scave
 */
public interface PropertyEditor {

    /**
     * 编辑属性
     * @param property 属性
     * @param symbol 属性方法
     */
    void edit(Context context, TLYProperty property, TCViewEditableProperty symbol, PropertyEditListener listener);
}
