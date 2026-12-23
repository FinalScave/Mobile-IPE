package cn.tiecode.android.project.config;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import androidx.annotation.NonNull;

import com.rapid.api.Platform;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.project.Project;
import com.rapid.api.project.component.running.TaskRunConfiguration;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.framework.data.notification.Banner;
import com.rapid.framework.data.notification.NotificationLevel;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.gen.GenAPKTask;

/**
 * 构建时显示时间的运行配置
 */
public abstract class TimedRunConfiguration extends TaskRunConfiguration {

    private final static int MSG_DETAIL = 1;
    private final static int MSG_CANCEL = 2;
    protected TiecodeAppProject project;
    private int buildSeconds = 0;
    private Handler mainHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(@NonNull Message msg) {
            if (msg.what == MSG_DETAIL) {
                sendBuildDetail();
                buildSeconds++;
                sendEmptyMessageDelayed(MSG_DETAIL, 1000);
            } else if (msg.what == MSG_CANCEL) {
                removeMessages(MSG_DETAIL);
                buildSeconds = 0;
            }
        }
    };

    public TimedRunConfiguration(TiecodeAppProject project) {
        this.project = project;
    }

    @Override
    public void prepare(ReadyPresentation presentation) {
        presentation.ready(false);
    }

    private void sendBuildDetail() {
        Windows windowContainer = Platform.getData(DomainDataKeys.WINDOWS);
        Banner banner = new Banner(
                "startDebugBuild", "正在执行构建 已进行" + buildSeconds + "秒", true);
        if (windowContainer != null) {
            windowContainer.showBanner(NotificationLevel.INFO, banner);
        }
    }

    @Override
    public void onStart() {
        buildSeconds = 0;
        mainHandler.sendEmptyMessage(MSG_DETAIL);
    }

    @Override
    public void onResult(ExecutorResult result) {
        mainHandler.sendEmptyMessage(MSG_CANCEL);
        if (result == ExecutorResult.SUCCESS) {
            runUI(() -> {
                Platform.getData(DomainDataKeys.WINDOWS).hideBanner();
            });
            GenAPKTask task = (GenAPKTask) project.getTasks().getTask(GenAPKTask.ID);
            String apkPath = task.getApkFile().getPath();
            onBuildSuccess(apkPath);
        } else {
            runUI(() -> {
                Windows windowContainer = Platform.getData(DomainDataKeys.WINDOWS);
                Banner banner = new Banner("buildFailed", "构建失败");
                if (windowContainer != null) {
                    windowContainer.showBanner(NotificationLevel.ERROR, banner, 1500);
                }
                getService(DomainServiceKeys.PAGE).openBuildLogPage();
            });
            onBuildFailed();
        }
    }

    @Override
    public Project getProject() {
        return project;
    }

    public abstract void onBuildSuccess(String apkPath);

    public void onBuildFailed() {
    }
}
