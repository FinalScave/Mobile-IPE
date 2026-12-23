package studio.java.base.lang.java;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.toolchain.java.JavaCodeFormatter;

import io.github.rosemoe.sora.lang.format.Formatter;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.text.TextRange;

/**
 * Java代码格式化器
 */
public class JavaFormatter implements Formatter {
    private boolean isRunning = false;
    private FormatResultReceiver receiver;

    @Override
    public void format(@NonNull Content text, @NonNull TextRange cursorRange) {
        this.isRunning = true;
        JavaCodeFormatter formatter = new JavaCodeFormatter();
        CharSequence formatted = formatter.formatText(String.valueOf(text));
        receiver.onFormatSucceed(formatted, cursorRange);
        this.isRunning = false;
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
        return isRunning;
    }

    @Override
    public void cancel() {

    }

    @Override
    public void destroy() {

    }
}
