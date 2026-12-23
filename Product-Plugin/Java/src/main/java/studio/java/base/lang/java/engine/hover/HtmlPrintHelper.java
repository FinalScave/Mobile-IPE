package studio.java.base.lang.java.engine.hover;

public final class HtmlPrintHelper {

    public static String printKeyword(String word) {
        return printColorWord(word, "${keywordColor}");
    }

    public static String printClass(String word) {
        return printColorWord(word, "${classColor}");
    }

    public static String printVariable(String word) {
        return printColorWord(word, "${variableColor}");
    }

    public static String printMethod(String word) {
        return printColorWord(word, "${methodColor}");
    }

    public static String printComment(String word) {
        return printColorWord(word, "${commentColor}");
    }

    public static String printColorWord(String word, String color) {
        String result = "<font color='" + color + "'>";
        result += word;
        result += "</font>";
        return result;
    }
}
