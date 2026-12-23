package studio.java.android.menu;

import android.graphics.drawable.Drawable;

import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.framework.domain.editor.BaseEditorMenuAction;
import com.rapid.util.android.ContextUtils;

import studio.java.R;
import studio.java.android.designer.LayoutDesignerPage;
import studio.java.base.util.ContextLocal;

public class DesignerEditorMenuAction extends BaseEditorMenuAction {
    private final static String ID_ANDROID_DESIGNER = "ID_ANDROID_DESIGNER";
    private final static int REQUEST_DESIGN = 11;

    @Override
    public void perform(Editor arg) {
        startPluginPageForResult(LayoutDesignerPage.class, REQUEST_DESIGN, (requestCode, resultCode, data) -> {

        });
    }

    @Override
    public String getId() {
        return ID_ANDROID_DESIGNER;
    }

    @Override
    public String getTitle() {
        return ContextLocal.currentContext().getString(R.string.android_layout_designer);
    }

    @Override
    public Drawable getIcon() {
        return ContextUtils.getDrawable(
                ContextLocal.currentContext(), R.drawable.ic_menu_android_layout_design);
    }
}
