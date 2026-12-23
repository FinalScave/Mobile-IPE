package studio.mediaview.music;

import com.rapid.api.framework.domain.window.OpeningWindowOption;

public class MusicOpeningOption extends OpeningWindowOption {
    @Override
    public String getChannel() {
        return MusicWindow.CHANNEL_MUSIC;
    }

    @Override
    public String getName() {
        return "在书契中播放音乐";
    }
}