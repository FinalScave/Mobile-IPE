package cn.tiecode.foundation.menu.file;

import android.graphics.drawable.Drawable;
import android.widget.Toast;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.project.structure.TreeNode;
import com.rapid.framework.BackgroundTask;
import com.rapid.framework.data.notification.Banner;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.framework.project.file.BaseFileMenuAction;
import com.rapid.api.project.structure.PSFile;
import com.rapid.api.project.structure.PSObject;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.notification.NotificationAction;
import com.rapid.framework.data.notification.NotificationLevel;

import cn.tiecode.foundation.tool.LibChooser;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.project.TieLibKeys;
import cn.tiecode.foundation.project.TiecodeProject;

public class ManageShengLibMenuAction extends BaseFileMenuAction {
    private final static NotificationAction[] LIB_CHANGE_ACTION = {
            new NotificationAction() {
                @Override
                public String getTitle() {
                    return "刷新";
                }

                @Override
                public void perform(DataHolder arg) {
                    Windows windowContainer = Platform.getData(DomainDataKeys.WINDOWS);
                    Banner banner = new Banner(
                            "libReloading",
                            "正在刷新工程配置...",
                            true
                    );
                    windowContainer.showBanner(NotificationLevel.INFO, banner);
                    BackgroundTask.getInstance().execute(() -> {
                        TiecodeLanguageContext.getInstance().reload(Platform.getProject());
                        BackgroundTask.getInstance().post(windowContainer::hideBanner);
                    });
                }
            }
    };

    @Override
    public String getId() {
        return "manageShengLib";
    }

    @Override
    public String getTitle() {
        return "管理绳包";
    }

    @Override
    public Drawable getIcon() {
        return null;
    }

    @Override
    public void perform(TreeNode<PSObject> arg) {
        chooseLibs(arg);
    }

    @Override
    public boolean isEnabled(TreeNode<PSObject> arg) {
        if (!(getProject() instanceof TiecodeProject)) {
            return false;
        }
        PSObject psObject = arg.getSource();
        if (psObject instanceof PSFile
                && psObject.isDirectory()
                && TieLibKeys.PROJECT_LIB_DIR.equals(psObject.getName())) {
            return true;
        }
        return false;
    }

    private void chooseLibs(TreeNode<PSObject> node) {
        LibChooser chooser = new LibChooser(getActivity(), (TiecodeProject) getProject());
        chooser.chooseLibs(new LibChooser.OnChooseListener() {
            @Override
            public void onNoAnyLib() {
                Toast.makeText(getActivity(), "当前没有安装任何绳包", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess() {
                getService(ProjectServiceKeys.STRUCTURE).notifyRefreshNode(node);
                Windows windowContainer = getData(DomainDataKeys.WINDOWS);
                Banner banner = new Banner(
                        "libConfigChanged",
                        "工程配置发生变化，是否刷新工程?",
                        LIB_CHANGE_ACTION
                );
                windowContainer.showBanner(NotificationLevel.WARNING, banner);
            }
        });
    }
}
