package studio.java.base.event;

import com.rapid.api.ext.framework.BaseObject;
import com.rapid.framework.data.notification.Banner;
import com.rapid.api.component.widget.window.DataSavable;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.framework.domain.window.WindowEvent;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.notification.NotificationAction;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.framework.vfs.VirtualFile;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.widget.CodeEditor;
import studio.java.api.project.JavaProject;

public class GradleWindowEvent extends BaseObject implements WindowEvent {
    private NotificationAction[] SYNC_ACTIONS = {
            new NotificationAction() {
                @Override
                public String getTitle() {
                    return "Sync";
                }

                @Override
                public void perform(DataHolder arg) {
                    Windows windowContainer = arg.getData(DomainDataKeys.WINDOWS);
                    Banner banner = new Banner(
                            "syncGradle", "Gradle sync...", true);
                    windowContainer.showBanner(NotificationLevel.INFO, banner);
                    syncGradle();
                }
            }
    };

    @Override
    public void onWindowCreate(Window window, VirtualFile virtualFile) {
        if (!"gradle".equals(virtualFile.getExtension())) {
            return;
        }
        if (!(window instanceof CodeEditor)) {
            return;
        }
        CodeEditor editor = (CodeEditor) window;
        editor.subscribeEvent(ContentChangeEvent.class, (event, unsubscribe) -> {
            if (event.getAction() != ContentChangeEvent.ACTION_SET_NEW_TEXT) {
                showSyncMessage("Gradle need sync", NotificationLevel.WARNING);
            }
        });
    }

    @Override
    public void onWindowAdd(Window window) {

    }

    private void showSyncMessage(String message, NotificationLevel level) {
        Windows windowContainer = getData(DomainDataKeys.WINDOWS);
        Banner banner = new Banner("syncGradle", message, SYNC_ACTIONS);
        windowContainer.showBanner(level, banner);
    }

    private void syncGradle() {
        Window window = getData(DomainDataKeys.WINDOWS).getActiveWindow();
        if (window instanceof DataSavable) {
            ((DataSavable) window).save();
        }
        JavaProject project = (JavaProject) getProject();
        ExecutorService service = Executors.newSingleThreadExecutor();
        service.execute(() -> {
            try {
                project.sync(new MyLoadingPresentation());
            } catch (Exception e) {
                e.printStackTrace();
                project.getLogger().trace(e);
                runUI(() -> {
                    showSyncMessage("Gradle sync failed", NotificationLevel.ERROR);
                });
            }
            service.shutdown();
        });
    }


    @Override
    public void onWindowSelect(Window window) {

    }

    @Override
    public void onWindowRemove(Window window) {

    }

    @Override
    public void onSave(Windows windows, boolean projectIsClosed) {

    }

    class MyLoadingPresentation implements ProjectManager.LoadingPresentation {
        @Override
        public void showBanner(NotificationLevel level, Banner banner) {
            Windows windowContainer = getData(DomainDataKeys.WINDOWS);
            runUI(() -> {
                windowContainer.showBanner(level, banner);
            });
        }

        @Override
        public void onSuccess() {
            Windows windowContainer = getData(DomainDataKeys.WINDOWS);
            runUI(() -> {
                windowContainer.hideBanner();
            });
        }

        @Override
        public void onFailure(Throwable e) {
            runUI(() -> {
                showSyncMessage("Gradle sync failed", NotificationLevel.ERROR);
            });
        }
    }
}
