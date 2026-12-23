package cn.tiecode.api.android.style.graphics;

import java.util.ArrayList;
import java.util.List;

public class Stroke implements StyleNode {
    public String width;
    public String color;
    public String dashWidth;

    @Override
    public String getNodeName() {
        return "stroke";
    }

    @Override
    public List<StyleAttribute> getAttributes() {
        List<StyleAttribute> attributes = new ArrayList<>();
        if (width != null) {
            attributes.add(new StyleAttributeImpl("android:width", width));
        }
        if (color != null) {
            attributes.add(new StyleAttributeImpl("android:color", color));
        }
        if (dashWidth != null) {
            attributes.add(new StyleAttributeImpl("android:dashWidth", dashWidth));
        }
        return attributes;
    }

    @Override
    public List<? extends StyleNode> getChildren() {
        return null;
    }
}
