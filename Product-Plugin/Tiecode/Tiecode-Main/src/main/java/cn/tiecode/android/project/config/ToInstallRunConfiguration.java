package cn.tiecode.android.project.config;

import android.widget.Toast;

import com.rapid.api.Platform;
import com.rapid.framework.BackgroundTask;
import com.rapid.framework.data.notification.Notification;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.util.android.ContentUtils;
import com.tiecode.setting.TiecodeSettingsBuilder;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.compiler.platform.android.AndroidOutput;

public abstract class ToInstallRunConfiguration extends TimedRunConfiguration {
    public ToInstallRunConfiguration(TiecodeAppProject project) {
        super(project);
    }

    @Override
    public void onBuildSuccess(String apkPath) {
        runUI(() -> {
            Notification notification = new Notification(
                    Notification.GROUP_BUILD,
                    "buildSuccess",
                    "构建成功",
                    "APK已生成至" + apkPath
            );
            Platform.getNotificationManager().fire(NotificationLevel.INFO, notification);
        });
        if (ContentUtils.isShizukuEnabled() && getSharedPreferences().getBoolean(TiecodeSettingsBuilder.KEY_USESHIZUKU,true)) {
            AndroidOutput output = project.getTasks().getTask(AndroidCompileWithTiecodecTask.class).getOutput();
            String packageName = output.productInfo.packageName;
            BackgroundTask.getInstance().produce(() -> {
                ContentUtils.installApkByShizuku(getActivity(), apkPath, packageName);
                return null;
            }, (res) -> {
                Toast.makeText(getActivity(), "应用已静默安装，开始启动", Toast.LENGTH_LONG).show();
            });
        } else {
            ContentUtils.installApk(getActivity(), apkPath);
        }
    }
}
