package cn.tiecode.foundation.event;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import androidx.annotation.NonNull;

import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.ext.framework.BaseEvent;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.extension.annotation.Import;
import com.rapid.framework.data.SharedPreferences;
import com.tiecode.setting.TiecodeSettingsBuilder;

public class TimedSaveProjectEvent extends BaseEvent implements ProjectLifecycleEvent {
    private final static int MSG_AUTO_SAVE = 1;
    private final static int MSG_DISABLE_SAVE = 2;

    @Import
    private SharedPreferences sharedPreferences;
    @Import
    private Logger logger;
    private long saveIntervalMs = 0;
    private boolean autoSaveDisabled = false;
    private final Handler autoSaveHandler = new Handler(Looper.getMainLooper(), new Handler.Callback() {
        @Override
        public boolean handleMessage(@NonNull Message msg) {
            if (msg.what == MSG_AUTO_SAVE) {
                Windows windowContainer = getData(DomainDataKeys.WINDOWS);
                runUI(() -> {
                    windowContainer.saveAll();
                });
                if (!autoSaveDisabled) {
                    autoSaveHandler.sendEmptyMessageDelayed(MSG_AUTO_SAVE, saveIntervalMs);
                }
            } else if (msg.what == MSG_DISABLE_SAVE) {
                autoSaveHandler.removeMessages(MSG_AUTO_SAVE);
                autoSaveDisabled = true;
            }
            return true;
        }
    });

    @Override
    public void beforeLoadingProject(Project project, ProjectManager<?> manager) {

    }

    @Override
    public void afterLoadingProject(Project project, ProjectManager<?> manager) {
        long saveIntervalSeconds = sharedPreferences.getInt(TiecodeSettingsBuilder.KEY_SAVE_INTERVAL, 0);
        this.saveIntervalMs = saveIntervalSeconds * 1000L;
        if (saveIntervalMs > 0) {
            logger.info("已开启定时保存, 保存间隔: " + saveIntervalSeconds + "秒");
            autoSaveHandler.sendEmptyMessageDelayed(MSG_AUTO_SAVE, saveIntervalMs);
        }
    }

    @Override
    public void onCloseProject(Project project, ProjectManager<?> manager) {
        autoSaveHandler.removeMessages(MSG_AUTO_SAVE);
        autoSaveHandler.sendEmptyMessage(MSG_DISABLE_SAVE);
    }
}
