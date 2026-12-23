package cn.tiecode.api.android.style.graphics;

import java.util.ArrayList;
import java.util.List;

public class Corners implements StyleNode {
    public String radius;
    public String topLeftRadius;
    public String topRightRadius;
    public String bottomLeftRadius;
    public String bottomRightRadius;

    @Override
    public String getNodeName() {
        return "corners";
    }

    @Override
    public List<StyleAttribute> getAttributes() {
        List<StyleAttribute> attributes = new ArrayList<>();
        if (radius != null) {
            attributes.add(new StyleAttributeImpl("android:radius", radius));
        }
        if (topLeftRadius != null) {
            attributes.add(new StyleAttributeImpl("android:topLeftRadius", topLeftRadius));
        }
        if (topRightRadius != null) {
            attributes.add(new StyleAttributeImpl("android:topRightRadius", topRightRadius));
        }
        if (bottomLeftRadius != null) {
            attributes.add(new StyleAttributeImpl("android:bottomLeftRadius", bottomLeftRadius));
        }
        if (bottomRightRadius != null) {
            attributes.add(new StyleAttributeImpl("android:bottomRightRadius", bottomRightRadius));
        }
        return attributes;
    }

    @Override
    public List<? extends StyleNode> getChildren() {
        return null;
    }
}
