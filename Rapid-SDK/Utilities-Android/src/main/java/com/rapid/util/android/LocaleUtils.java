package com.rapid.util.android;

import java.util.Locale;

public final class LocaleUtils {

    public static boolean isChinese() {
        return "zh".equals(Locale.getDefault().getLanguage());
    }

    public static boolean isEnglish() {
        return "en".equals(Locale.getDefault().getLanguage());
    }

}
