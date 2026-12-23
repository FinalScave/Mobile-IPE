package com.rapid.util.text;

/**
 * 字符串处理工具
 *
 * @author Scave
 */
public class StringUtils {
    /**
     * 转换U码
     *
     * @param unicodeStr 文本
     */
    public static String convertUnicode(String unicodeStr) {
        if (null == unicodeStr || "".equals(unicodeStr)) {
            return unicodeStr;
        }
        StringBuilder sb = new StringBuilder();
        int i = -1;
        int pos = 0;
        while ((i = unicodeStr.indexOf("\\u", pos)) != -1) {
            sb.append(unicodeStr.substring(pos, i));
            if (i + 5 < unicodeStr.length()) {
                pos = i + 6;
                sb.append((char) Integer.parseInt(unicodeStr.substring(i + 2, i + 6), 16));
            }
        }
        sb.append(unicodeStr.substring(pos));
        return sb.toString();
    }

    /**
     * 截取子文本
     *
     * @param source 文本
     * @param start  开始文本
     * @param end    结束文本
     */
    public static String subString(String source, String start, String end) {
        int st = source.indexOf(start);
        if (st == -1) {
            return "";
        }
        source = source.substring(st);
        int en = source.indexOf(end);
        if (en == -1) {
            return "";
        }
        return source.substring(start.length(), en);
    }

    public static boolean isEqual(String str1, String str2) {
        if (str1 == null && str2 == null) {
            return true;
        } else if (str1 == null || str2 == null) {
            return false;
        } else {
            return str1.equals(str2);
        }
    }

    public static boolean isEqualIgnoreCase(String str1, String str2) {
        if (str1 == null && str2 == null) {
            return true;
        } else if (str1 == null || str2 == null) {
            return false;
        } else {
            return str1.equalsIgnoreCase(str2);
        }
    }

    public static boolean isEmpty(String text) {
        return text == null || text.length() == 0;
    }
}
