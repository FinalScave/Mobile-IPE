package cn.tiecode.foundation.menu.code;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.notification.Banner;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.util.android.ContextUtils;

import cn.tiecode.R;
import cn.tiecode.foundation.tool.LibInstaller;
import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.foundation.util.ContextLocal;
import cn.tiecode.foundation.util.FileSuffixesExt;

public class InstallShengLibMenuAction extends BaseDomainMenuAction {
    private final static String[] FILE_SUFFIXES = {FileSuffixesExt.LIB_PACKAGE};

    @Override
    public String getId() {
        return "installShengLib";
    }

    @Override
    public String getTitle() {
        return "安装绳包";
    }

    @Override
    public Drawable getIcon() {
        Context context = ContextLocal.currentContext();
        return ContextUtils.getDrawable(context, R.drawable.ic_menu_tiecode_lib_install);
    }

    @Override
    public boolean isEnabled(DataHolder arg) {
        return getProject() instanceof TiecodeProject;
    }

    @Override
    public void perform(DataHolder arg) {
        openFileSelector(FILE_SUFFIXES, this::installLib);
    }

    private void installLib(String path) {
        Windows windowContainer = getData(DomainDataKeys.WINDOWS);
        TiecodeProject project = (TiecodeProject) getProject();
        LibInstaller installer = new LibInstaller(getActivity(), project);
        installer.installLib(path, new LibInstaller.OnInstallListener() {
            @Override
            public void onStart() {
                Banner banner = new Banner(
                        "installLib", "安装绳包...",  true);
                windowContainer.showBanner(NotificationLevel.INFO, banner);
            }

            @Override
            public void onDuplicate() {
                Banner banner = new Banner("libConflict", "绳包名称冲突！");
                windowContainer.showBanner(NotificationLevel.WARNING, banner);
            }

            @Override
            public void onCancel() {
                windowContainer.hideBanner();
            }

            @Override
            public void onSuccess() {
                Banner banner = new Banner("installLibSuccess", "成功安装绳包！");
                windowContainer.showBanner(NotificationLevel.INFO, banner, 1500);
            }

            @Override
            public void onFailure() {
                Banner banner = new Banner("installLibFailed", "安装绳包失败！");
                windowContainer.showBanner(NotificationLevel.ERROR, banner, 1500);
            }
        });
    }
}
