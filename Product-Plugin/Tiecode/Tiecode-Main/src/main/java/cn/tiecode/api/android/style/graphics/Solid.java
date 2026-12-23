package cn.tiecode.api.android.style.graphics;

import java.util.Collections;
import java.util.List;

public class Solid implements StyleNode {
    public String color;

    @Override
    public String getNodeName() {
        return "solid";
    }

    @Override
    public List<StyleAttribute> getAttributes() {
        StyleAttribute attribute = new StyleAttributeImpl("android:color", color);
        return Collections.singletonList(attribute);
    }

    @Override
    public List<? extends StyleNode> getChildren() {
        return null;
    }
}
