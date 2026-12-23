package cn.tiecode.api.android.style.graphics;

import java.util.ArrayList;
import java.util.List;

public class Shape implements StyleNode {
    public String shape;
    public Corners corners;
    public Solid solid;
    public Stroke stroke;

    @Override
    public String getNodeName() {
        return "shape";
    }

    @Override
    public List<StyleAttribute> getAttributes() {
        StyleAttribute attribute = new StyleAttributeImpl("android:shape", shape);
        List<StyleAttribute> attributes = new ArrayList<>();
        attributes.add(attribute);
        return attributes;
    }

    @Override
    public List<? extends StyleNode> getChildren() {
        List<StyleNode> children = new ArrayList<>();
        if (corners != null) {
            children.add(corners);
        }
        if (solid != null) {
            children.add(solid);
        }
        if (stroke != null) {
            children.add(stroke);
        }
        return children;
    }
}