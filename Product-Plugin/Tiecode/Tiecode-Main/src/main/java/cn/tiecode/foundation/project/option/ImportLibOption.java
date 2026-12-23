package cn.tiecode.foundation.project.option;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import com.rapid.api.framework.common.intent.SuffixedIntentLaunchHandler;

import cn.tiecode.foundation.tool.LibInstaller2;
import cn.tiecode.foundation.util.FileSuffixesExt;

public class ImportLibOption extends SuffixedIntentLaunchHandler {
    @Override
    public String getSupportedSuffix() {
        return FileSuffixesExt.LIB_PACKAGE;
    }

    @Override
    public void handleFile(Context context, String path, LaunchPresentation presentation) {
        LibInstaller2 installer = new LibInstaller2(context);
        installer.installLib(path, new LibInstaller2.OnInstallListener() {
            @Override
            public void onCancel() {
                presentation.exitApp("绳包取消安装", Toast.LENGTH_LONG);
            }

            @Override
            public void onSuccess() {
                presentation.enterApp("绳包安装成功", Toast.LENGTH_SHORT);
            }

            @Override
            public void onFailure() {
                presentation.exitApp("绳包安装失败", Toast.LENGTH_LONG);
            }
        });
    }

    @Override
    public void handleFile(Context context, Uri uri, LaunchPresentation presentation) {
        LibInstaller2 installer = new LibInstaller2(context);
        installer.installLib(uri, new LibInstaller2.OnInstallListener() {
            @Override
            public void onCancel() {
                presentation.exitApp("绳包取消安装", Toast.LENGTH_LONG);
            }

            @Override
            public void onSuccess() {
                presentation.enterApp("绳包安装成功", Toast.LENGTH_SHORT);
            }

            @Override
            public void onFailure() {
                presentation.exitApp("绳包安装失败", Toast.LENGTH_LONG);
            }
        });
    }
}
