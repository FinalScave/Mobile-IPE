package cn.tiecode.foundation.util;

/**
 * 包名检查器
 * @author Scave
 */
public final class PackageNameChecker {
    public static String checkPackageName(String packageName) {
        if (!packageName.contains(".")) {
            return "软件包名至少需要一个'.'";
        }
        if (!checkIdentifier(packageName)) {
            return "软件包名以'.'分割的每一个名称必须为合法标识符";
        }
        return null;
    }

    private static boolean checkIdentifier(String pkg) {
        String[] words = pkg.split("\\.");
        for (String word : words) {
            if (word.length() == 0) {
                return false;
            }
            if (word.contains(" ")) {
                return false;
            }
            if (!Character.isJavaIdentifierStart(word.charAt(0))) {
                return false;
            }
        }
        return true;
    }
}
