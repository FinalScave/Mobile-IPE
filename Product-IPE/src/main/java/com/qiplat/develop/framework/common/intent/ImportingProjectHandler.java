package com.qiplat.develop.framework.common.intent;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.api.framework.common.intent.IntentLaunchHandler;
import com.rapid.api.framework.project.primary.ProjectImportingCallback;
import com.rapid.api.project.preview.DefaultProjectPreview;
import com.qiplat.develop.AppConfig;
import com.qiplat.develop.R;
import com.qiplat.develop.framework.project.base.ProjectUtils;

public class ImportingProjectHandler implements IntentLaunchHandler {

    @Override
    public boolean canHandleFile(String path) {
        return path.endsWith(FileSuffixes.SOURCE_ZIP)
                || path.endsWith(AppConfig.Feature.SUFFIX_SOURCE_ZIP);
    }

    @Override
    public boolean canHandleFile(Uri uri) {
        final String path = uri.getPath();
        return canHandleFile(path);
    }

    @Override
    public void handleFile(Context context, String path, LaunchPresentation presentation) {
        ProjectUtils.loadBackup(context, path, new DefaultImportProjectCallback(context, presentation));
    }

    @Override
    public void handleFile(Context context, Uri uri, LaunchPresentation presentation) {
        ProjectUtils.loadBackup(context, uri, new DefaultImportProjectCallback(context, presentation));
    }

    private static class DefaultImportProjectCallback implements ProjectImportingCallback {
        Context context;
        LaunchPresentation presentation;

        public DefaultImportProjectCallback(Context context, LaunchPresentation presentation) {
            this.context = context;
            this.presentation = presentation;
        }

        @Override
        public void onSuccess(@NonNull DefaultProjectPreview project) {
            presentation.enterApp(
                    context.getString(R.string.tip_import_project_success),
                    Toast.LENGTH_LONG
            );
        }

        @Override
        public void onFailure() {
            presentation.exitApp(
                    context.getString(R.string.tip_import_project_fail),
                    Toast.LENGTH_LONG
            );
        }
    }
}
