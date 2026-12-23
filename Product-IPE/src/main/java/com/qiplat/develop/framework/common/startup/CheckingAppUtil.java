package com.qiplat.develop.framework.common.startup;

import android.content.Context;

public final class CheckingAppUtil {

    public static void checkUserLicense(Context context, CheckUserLicenseCallback callback) {
        callback.onPass();
    }

    public static void checkUpdate(Context context, CheckUpdateCallback callback) {
        callback.onNoUpdate();
    }

    public interface CheckUpdateCallback {
        void onNewVersion(String description, boolean directDownload, boolean force, String downloadUrl);

        void onNoUpdate();
    }
    public interface CheckUserLicenseCallback {
        void onPass();
        void onConfirming();
        void onNoLicense();
    }
}
