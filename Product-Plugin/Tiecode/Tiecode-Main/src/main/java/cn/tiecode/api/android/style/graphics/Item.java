package cn.tiecode.api.android.style.graphics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Item implements StyleNode {
    public List<State> states;
    public Shape shape;

    @Override
    public String getNodeName() {
        return "item";
    }

    @Override
    public List<StyleAttribute> getAttributes() {
        if (states == null) {
            return null;
        }
        List<StyleAttribute> attributes = new ArrayList<>();
        for (State state : states) {
            StyleAttribute attribute = new StyleAttributeImpl(state.name, String.valueOf(state.value));
            attributes.add(attribute);
        }
        return attributes;
    }

    @Override
    public List<StyleNode> getChildren() {
        return Collections.singletonList(shape);
    }

    public static class State {
        public String name;
        public String chineseName;
        public boolean value;
    }
}
