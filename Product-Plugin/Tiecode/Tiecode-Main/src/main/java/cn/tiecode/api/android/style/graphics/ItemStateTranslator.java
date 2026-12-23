package cn.tiecode.api.android.style.graphics;

/**
 * item state名称翻译器
 * @author Scave
 */
public final class ItemStateTranslator {
    public final static String[] CHINESE_NAMES = {
            "按下 - 真", "按下 - 假",
            "选中 - 真", "选中 - 假",
            "选择 - 真", "选择 - 假",
            "焦点 - 真", "焦点 - 假"
    };
    public final static String[] XML_NAMES = {
            "android:state_pressed",
            "android:state_checked",
            "android:state_selected",
            "android:state_focused"
    };

    public static String xmlName2ChineseName(String xmlName) {
        for (int i = 0; i < XML_NAMES.length; i++) {
            if (XML_NAMES[i].endsWith(xmlName)) {
                return CHINESE_NAMES[i * 2];
            }
        }
        return null;
    }

    public static String xmlName2ChineseName(String xmlName, boolean value) {
        for (int i = 0; i < XML_NAMES.length; i++) {
            if (XML_NAMES[i].endsWith(xmlName)) {
                if (value) {
                    return CHINESE_NAMES[i * 2];
                } else {
                    return CHINESE_NAMES[i * 2 + 1];
                }
            }
        }
        return null;
    }

    public static String chineseName2XMLName(String chineseName) {
        for (int i = 0; i < CHINESE_NAMES.length; i++) {
            if (CHINESE_NAMES[i].endsWith(chineseName)) {
                return XML_NAMES[i / 2];
            }
        }
        return null;
    }
}
