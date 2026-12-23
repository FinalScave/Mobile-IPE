package com.qiplat.develop.framework.common.intent;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.qiplat.develop.AppConfig;
import com.qiplat.develop.R;
import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.api.framework.common.intent.IntentLaunchHandler;
import com.rapid.framework.program.ProgramInstaller;
import com.rapid.framework.program.ProgramManager;
import com.rapid.framework.program.wrapper.ProgramWrapper;
import com.rapid.program.impl.manager.ProgramManagerImpl;
import com.rapid.util.file.FileUtils;

public class ImportingPluginHandler implements IntentLaunchHandler {

    @Override
    public boolean canHandleFile(String path) {
        return path.endsWith(FileSuffixes.PROGRAM_PACKAGE);
    }

    @Override
    public boolean canHandleFile(Uri uri) {
        final String path = uri.getPath();
        return canHandleFile(path);
    }

    @Override
    public void handleFile(Context context, String path, LaunchPresentation presentation) {
        ProgramManager programManager =  ProgramManagerImpl.getInstance();
        programManager.installProgram(context, path,
                new DefaultInstallPluginCallback(context, presentation, programManager));
    }

    @Override
    public void handleFile(Context context, Uri uri, LaunchPresentation presentation) {
        ProgramManager programManager =  ProgramManagerImpl.getInstance();
        programManager.installProgram(context, uri,
                new DefaultInstallPluginCallback(context, presentation, programManager));
    }

    private static class DefaultInstallPluginCallback implements ProgramInstaller.InstallProgramCallback {
        Context context;
        LaunchPresentation presentation;
        ProgramManager programManager;

        public DefaultInstallPluginCallback(
                Context context,
                LaunchPresentation presentation,
                ProgramManager programManager
        ) {
            this.context = context;
            this.presentation = presentation;
            this.programManager = programManager;
        }

        @Override
        public void onSuccess(@NonNull ProgramWrapper<?, ?, ?> wrapper, boolean needReboot) {
            //如果不是结绳则不允许安装中文插件
            if (!AppConfig.isTiecode() && wrapper.getModel().getId().startsWith("cn.tiecode")) {
                FileUtils.delete(wrapper.getModel().getProgramDir());
                presentation.exitApp(
                        context.getString(R.string.tip_plugin_install_tiecode),
                        Toast.LENGTH_LONG
                );
                return;
            }
            try {
                if (needReboot) {
                    presentation.exitApp(
                            context.getString(R.string.tip_plugin_install_require_reboot),
                            Toast.LENGTH_LONG
                    );
                } else {
                    programManager.activateProgram(wrapper);
                    presentation.enterApp(
                            context.getString(R.string.tip_plugin_install_start),
                            Toast.LENGTH_SHORT
                    );
                }
            } catch (Throwable e) {
                e.printStackTrace();
                FileUtils.delete(wrapper.getModel().getProgramDir());
                presentation.exitApp(
                        context.getString(R.string.tip_plugin_install_load_fail),
                        Toast.LENGTH_LONG
                );
            }
        }

        @Override
        public void onFailure(@NonNull String msg) {
            presentation.exitApp(msg, Toast.LENGTH_LONG);
        }
    }
}
