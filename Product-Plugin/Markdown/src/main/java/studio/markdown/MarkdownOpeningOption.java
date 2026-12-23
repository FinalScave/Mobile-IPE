package studio.markdown;

import com.rapid.api.framework.domain.window.OpeningWindowOption;

public class MarkdownOpeningOption extends OpeningWindowOption {

    @Override
    public String getName() {
        return "编辑Markdown";
    }

    @Override
    public String getChannel() {
        return MarkdownWindow.CHANNEL_MARKDOWN;
    }
}