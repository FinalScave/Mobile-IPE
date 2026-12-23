package com.qiplat.develop.framework.common.intent;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.api.ext.framework.BaseObject;
import com.rapid.api.framework.common.intent.IntentLaunchHandler;
import com.qiplat.develop.R;

public class ImportingEditorThemeHandler extends BaseObject implements IntentLaunchHandler {

    @Override
    public boolean canHandleFile(String path) {
        return path.endsWith(FileSuffixes.EDITOR_THEME_PACKAGE);
    }

    @Override
    public boolean canHandleFile(Uri uri) {
        final String path = uri.getPath();
        return canHandleFile(path);
    }

    @Override
    public void handleFile(Context context, String path, LaunchPresentation presentation) {
        if (getEditorThemeService().importTheme(path)) {
            handleImportSuccess(context, presentation);
        } else {
            handleImportFailed(context, presentation);
        }
    }

    @Override
    public void handleFile(Context context, Uri uri, LaunchPresentation presentation) {
        if (getEditorThemeService().importTheme(uri)) {
            handleImportSuccess(context, presentation);
        } else {
            handleImportFailed(context, presentation);
        }
    }

    private void handleImportSuccess(Context context, LaunchPresentation presentation) {
        presentation.exitApp(
                context.getString(R.string.tip_import_theme_success), Toast.LENGTH_LONG
        );
    }

    private void handleImportFailed(Context context, LaunchPresentation presentation) {
        presentation.exitApp(
                context.getString(R.string.tip_import_theme_fail), Toast.LENGTH_LONG
        );
    }
}
