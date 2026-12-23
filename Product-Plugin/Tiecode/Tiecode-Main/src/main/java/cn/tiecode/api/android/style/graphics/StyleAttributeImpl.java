package cn.tiecode.api.android.style.graphics;

/**
 * 节点属性实现类
 * @author Scave
 */
public class StyleAttributeImpl implements StyleAttribute {
    private final String name;
    private final String value;

    public StyleAttributeImpl(String name, String value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getValue() {
        return value;
    }
}
