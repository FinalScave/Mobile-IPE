package cn.tiecode.api.android.style.graphics;

import java.util.List;

/**
 * 样式节点
 * @author Scave
 */
public interface StyleNode {
    StyleAttribute NS_ANDROID = new StyleAttributeImpl(
            "xmlns:android",
            "http://schemas.android.com/apk/res/android"
    );

    /**
     * 获取节点名称
     * @return 节点名称
     */
    String getNodeName();

    /**
     * 获取属性列表
     * @return 属性列表
     */
    List<StyleAttribute> getAttributes();

    /**
     * 获取子节点列表
     * @return 子节点列表
     */
    List<? extends StyleNode> getChildren();
}
