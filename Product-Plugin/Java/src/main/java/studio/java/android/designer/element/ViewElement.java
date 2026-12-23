package studio.java.android.designer.element;

import android.view.View;

import com.rapid.api.component.designer.element.AbstractElement;
import com.rapid.api.component.designer.element.ElementClass;

public class ViewElement extends AbstractElement {
    private View view;

    public ViewElement(ElementClass elementClass, View view) {
        super(elementClass);
        this.view = view;
    }

    @Override
    public String getDisplayInfo() {
        return "测试组件";
    }
}
