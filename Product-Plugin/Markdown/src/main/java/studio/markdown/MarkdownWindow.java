package studio.markdown;

import android.content.Context;
import android.view.View;

import com.rapid.android.ui.widget.editor.VisualizeState;
import com.rapid.api.component.widget.window.DataSavable;
import com.rapid.android.ui.widget.editor.CodeVisualizeView;
import com.rapid.framework.vfs.VirtualFile;

public class MarkdownWindow extends CodeVisualizeView<VisualizeState> implements DataSavable {
    public final static String CHANNEL_MARKDOWN = "markdown";
    private MarkdownView markdownView;

    public MarkdownWindow(Context context) {
        super(context);
    }

    @Override
    public View createVisualizeView(Context context) {
        this.markdownView = new MarkdownView(context);
        return markdownView;
    }

    @Override
    public String getChannel() {
        return CHANNEL_MARKDOWN;
    }

    @Override
    public void openVirtualFile(VirtualFile virtualFile) {
        super.openVirtualFile(virtualFile);
    }

    @Override
    public void gotoEditMode() {

    }

    @Override
    public void gotoVisualizeMode() {
        String text = getEditor().getText().toString();
        markdownView.loadMarkdown(text);
    }

    @Override
    public boolean save() {
        return getEditor().save();
    }

    @Override
    public VisualizeState getState() {
        return getBaseState();
    }

    @Override
    public void insertText(int line, int column, String text) {
        getEditor().insertText(line, column, text);
    }

    @Override
    public void setSelection(int line, int column) {
        getEditor().setSelection(line, column);
    }
}
