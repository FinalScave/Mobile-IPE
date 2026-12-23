package cn.tiecode.api.android.style.graphics;

import java.util.ArrayList;
import java.util.List;

public class Selector implements StyleNode {
    public List<Item> items;

    @Override
    public String getNodeName() {
        return "selector";
    }

    @Override
    public List<StyleAttribute> getAttributes() {
        List<StyleAttribute> attributes = new ArrayList<>();
        return attributes;
    }

    @Override
    public List<? extends StyleNode> getChildren() {
        return items;
    }
}
