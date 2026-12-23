package studio.apksupport.view;

import com.rapid.api.framework.domain.window.OpeningWindowOption;

public class ApkViewOpeningOption extends OpeningWindowOption {
    @Override
    public String getName() {
        return "查看APK";
    }

    @Override
    public String getChannel() {
        return ApkViewerWindow.CHANNEL_APK_VIEW;
    }
}
