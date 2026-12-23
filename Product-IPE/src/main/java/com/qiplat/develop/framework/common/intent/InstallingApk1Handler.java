package com.qiplat.develop.framework.common.intent;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import com.rapid.api.framework.common.intent.IntentLaunchHandler;
import com.qiplat.develop.R;
import com.rapid.util.android.ContentUtils;

public class InstallingApk1Handler implements IntentLaunchHandler {

    private final static String SUFFIX_APK1 = ".apk.1";

    @Override
    public boolean canHandleFile(String path) {
        return path.endsWith(SUFFIX_APK1);
    }

    @Override
    public boolean canHandleFile(Uri uri) {
        final String path = uri.getPath();
        return canHandleFile(path);
    }

    @Override
    public void handleFile(Context context, String path, LaunchPresentation presentation) {
        ContentUtils.installApk(context, path);
        presentation.exitApp(context.getString(R.string.tip_install_apk1), Toast.LENGTH_LONG);
    }

    @Override
    public void handleFile(Context context, Uri uri, LaunchPresentation presentation) {
        ContentUtils.installApk(context, uri);
        presentation.exitApp(context.getString(R.string.tip_install_apk1), Toast.LENGTH_LONG);
    }
}
