package cn.tiecode.android.layout.property.editor;

import android.content.Context;

import com.rapid.android.ui.widget.dialog.FileSelectorDialog;
import com.rapid.api.Platform;
import com.rapid.api.project.Project;

import cn.tiecode.android.layout.util.LayoutResourcePathResolver;
import cn.tiecode.api.android.layout.editor.PropertyEditListener;
import cn.tiecode.api.android.layout.editor.PropertyEditor;
import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 图片选择器
 * @author Scave
 */
public class ImageSelector implements PropertyEditor {
    private String currentPath;

    public ImageSelector(String currentPath) {
        this.currentPath = currentPath;
    }

    @Override
    public void edit(Context context, TLYProperty property, TCViewEditableProperty symbol, PropertyEditListener listener) {
        Project project = Platform.getProject();
        FileSelectorDialog sheet = new FileSelectorDialog(context, project.getProjectDir());
        sheet.setOnPathSelectListener(file -> {
            String filepath = file.getPath();
            String path = LayoutResourcePathResolver.makeCompilerRelativePath(
                    currentPath,
                    filepath,
                    project.getProjectDir()
            );
            TLYOperator.setPropertyValue(property, path);
            listener.onSuccess();
        });
        sheet.show();
    }
}
