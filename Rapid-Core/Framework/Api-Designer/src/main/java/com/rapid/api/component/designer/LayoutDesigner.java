package com.rapid.api.component.designer;

import android.view.View;

import com.rapid.api.component.designer.property.Editor;
import com.rapid.api.component.designer.element.ElementProvider;

/**
 * 布局设计器接口
 */
public interface LayoutDesigner {
    void setElementProvider(ElementProvider elementProvider);

    void setPropertyEditor(Editor editor);

    void setContentView(View view);

    ElementTree getElementTree();

    OperationBar getOperationBar();

    void addViewToLeft(View view);

    void setDesignPresentation(DesignPresentation presentation);

    interface DesignPresentation {
        void showMissingActiveElement();
    }
}
