package cn.tiecode.foundation.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.tiecode.compiler.component.TCSourceMapping;

public final class MatchUtils {
    public final static Pattern PATTERN_NAME_JAVA = Pattern.compile(
            "rn_[0-9a-zA-Z_]+");

    public static String processMsg(Pattern pattern, String message, TCSourceMapping maps) {
        Matcher matcher = pattern.matcher(message);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String name = matcher.group();
            String originName = TCMappingUtils.getOriginalName(maps, name);
            if (!originName.equals(name)) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(originName));
            }
        }
        matcher.appendTail(result);
        return result.toString();
    }

    public static String processJavaMsg(String message, TCSourceMapping maps) {
        return processMsg(PATTERN_NAME_JAVA, message, maps);
    }
}
