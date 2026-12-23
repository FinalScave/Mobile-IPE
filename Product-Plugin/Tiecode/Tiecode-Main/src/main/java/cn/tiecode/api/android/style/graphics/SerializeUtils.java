package cn.tiecode.api.android.style.graphics;

import java.util.List;

public final class SerializeUtils {
    public static String serializeStyleNode(StyleNode node) {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "\n" +
                serializeStyleNodeInternal(node, 0);
    }

    private static String serializeStyleNodeInternal(StyleNode node, int tab) {
        StringBuilder builder = new StringBuilder();
        printTab(builder, tab);
        builder.append("<").append(node.getNodeName());
        List<StyleAttribute> attributes = node.getAttributes();
        if (tab == 0) {
            attributes.add(0, StyleNode.NS_ANDROID);
        }
        builder.append(attributesToString(attributes)).append(">");
        List<? extends StyleNode> children = node.getChildren();
        if (children != null) {
            for (StyleNode child : children) {
                builder.append("\n");
                builder.append(serializeStyleNodeInternal(child, tab + 1));
            }
        }
        builder.append("\n");
        printTab(builder, tab);
        builder.append("</").append(node.getNodeName()).append(">");
        return builder.toString();
    }

    private static void printTab(StringBuilder builder, int tab) {
        for (int i = 0; i < tab; i++) {
            builder.append("\t");
        }
    }

    public static String attributesToString(List<StyleAttribute> attributes) {
        String result = "";
        if (attributes == null) {
            return result;
        }
        for (StyleAttribute attribute : attributes) {
            result += " ";
            result += attribute.getName();
            result += "=";
            result += "\"" + attribute.getValue() + "\"";
        }
        return result;
    }
}
