package cn.tiecode.android.layout.property.editor;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;

import com.qiplat.open.ui.widget.dialog.QiBottomCheckListDialog;

import cn.tiecode.api.android.layout.editor.PropertyEditListener;
import cn.tiecode.api.android.layout.editor.PropertyEditor;
import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 图片框拉伸方式属性编辑器
 * @author Scave
 */
public class ScaleTypeEditor implements PropertyEditor {
    private final static ImageView.ScaleType[] TYPES = {
            ImageView.ScaleType.FIT_XY,
            ImageView.ScaleType.CENTER,
            ImageView.ScaleType.FIT_START,
            ImageView.ScaleType.FIT_CENTER,
            ImageView.ScaleType.FIT_END,
            ImageView.ScaleType.MATRIX,
            ImageView.ScaleType.CENTER_CROP,
            ImageView.ScaleType.CENTER_INSIDE
    };
    private final static String[] NAMES = {
            "完全拉伸", "居中", "左上角拉伸", "自适应居中", "右下角拉伸",
            "矩阵", "裁切居中", "内置居中"
    };

    @Override
    public void edit(Context context, TLYProperty property,
                     TCViewEditableProperty symbol, PropertyEditListener listener) {
        final int[] result = {3};
        String propertyName = TLYOperator.getPropertyName(property);
        QiBottomCheckListDialog dialog = QiBottomCheckListDialog.make(context);
        dialog.setTitle("属性-" + propertyName);
        dialog.setItems(NAMES, new QiBottomCheckListDialog.OnItemCheckedListener() {
            @Override
            public void onChecked(boolean checked, int index) {
                if (checked) {
                    result[0] = index;
                }
            }
        });
        dialog.setPositiveButton("确定", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TLYOperator.setPropertyValue(property, result[0]);
                listener.onSuccess();
                dialog.dismiss();
            }
        });
    }
}
