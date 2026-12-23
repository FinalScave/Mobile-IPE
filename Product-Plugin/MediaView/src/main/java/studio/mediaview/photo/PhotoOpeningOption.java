package studio.mediaview.photo;

import com.rapid.api.framework.domain.window.OpeningWindowOption;

public class PhotoOpeningOption extends OpeningWindowOption {
    @Override
    public String getName() {
        return "查看图片";
    }

    @Override
    public String getChannel() {
        return PhotoWindow.CHANNEL_PHOTO;
    }
}