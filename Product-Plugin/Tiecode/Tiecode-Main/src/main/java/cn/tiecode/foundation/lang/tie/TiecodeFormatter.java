package cn.tiecode.foundation.lang.tie;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import cn.tiecode.compiler.TCIDEService;
import io.github.rosemoe.sora.lang.format.Formatter;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.text.TextRange;

/**
 * 格式化器
 * @author Scave
 */
public class TiecodeFormatter implements Formatter {
    private boolean running;
    private FormatResultReceiver receiver;

    @Override
    public void format(@NonNull Content text, @NonNull TextRange cursorRange) {
        this.running = true;
        String formatted = TCIDEService.formatText(text.toString());
        receiver.onFormatSucceed(formatted, cursorRange);
        this.running = false;
    }

    @Override
    public void formatRegion(@NonNull Content text, @NonNull TextRange rangeToFormat, @NonNull TextRange cursorRange) {

    }

    @Override
    public void setReceiver(@Nullable FormatResultReceiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public void destroy() {
        running = false;
    }
}