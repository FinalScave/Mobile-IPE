package com.rapid.fcp;

import androidx.core.util.Consumer;

import java.util.Arrays;
import java.util.List;

public final class FcpUnion {
    private static List<String> unionAppIds = Arrays.asList(
            "com.tiecode.develop",
            "com.qiplat.studio"
    );

    public static void forEachApp(Consumer<String> consumer) {
        for (String unionAppId : unionAppIds) {
            consumer.accept(unionAppId);
        }
    }
}
