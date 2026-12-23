package studio.apksupport.view;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.rapid.api.component.widget.window.Window;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.framework.vfs.VirtualFile;

public class ApkViewerWindow extends FrameLayout implements Window {
    public final static String CHANNEL_APK_VIEW = "viewApk";
    private LocalVirtualFile apkVirtualFile;

    public ApkViewerWindow(@NonNull Context context) {
        super(context);
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public String getName() {
        return apkVirtualFile.getName();
    }

    @Override
    public String getChannel() {
        return CHANNEL_APK_VIEW;
    }

    @Override
    public VirtualFile getVirtualFile() {
        return apkVirtualFile;
    }

    @Override
    public void openVirtualFile(VirtualFile virtualFile) {
        this.apkVirtualFile = (LocalVirtualFile) virtualFile;
        viewApk();
    }

    @Override
    public void updateVirtualFile(VirtualFile virtualFile) {
        this.apkVirtualFile = (LocalVirtualFile) virtualFile;
        viewApk();
    }

    @Override
    public void onClose() {

    }

    private void viewApk() {
        // TODO 实现View Apk
    }
}
