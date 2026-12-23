package studio.mediaview.web;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;

import com.rapid.android.ui.widget.webkit.X5WebView;
import com.rapid.api.component.widget.web.WebViewWindow;
import com.rapid.framework.vfs.VirtualFile;

public class SimpleWebViewWindow extends X5WebView implements WebViewWindow {
    public final static String CHANNEL_WEB = "web";
    private VirtualFile virtualFile;

    public SimpleWebViewWindow(@NonNull Context context) {
        super(context);
    }

    @Override
    public boolean canSearch() {
        return false;
    }

    @Override
    public void search(String text) {

    }

    @Override
    public void search(String text, boolean ignoreCase, boolean useRegex) {

    }

    @Override
    public void stopSearch() {

    }

    @Override
    public boolean gotoPrevious() {
        return false;
    }

    @Override
    public boolean gotoNext() {
        return false;
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public String getName() {
        return virtualFile.getName();
    }

    @Override
    public String getChannel() {
        return CHANNEL_WEB;
    }

    @Override
    public VirtualFile getVirtualFile() {
        return virtualFile;
    }

    @Override
    public void openVirtualFile(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
    }

    @Override
    public void updateVirtualFile(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
    }

    @Override
    public void onClose() {

    }
}
