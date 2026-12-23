package cn.tiecode.android.layout.property.editor;

import android.content.Context;
import android.text.InputType;
import android.view.View;

import com.qiplat.open.ui.widget.dialog.QiBottomCheckListDialog;

import cn.tiecode.api.android.layout.editor.PropertyEditListener;
import cn.tiecode.api.android.layout.editor.PropertyEditor;
import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 对齐方式属性编辑器
 * @author Scave
 */
public class InputTypePropertyEditor implements PropertyEditor {
    private final static int[] TYPES = {
            InputType.TYPE_CLASS_TEXT,
            InputType.TYPE_CLASS_NUMBER,
            InputType.TYPE_CLASS_PHONE,
            InputType.TYPE_CLASS_DATETIME,
            0X81
    };
    private final static String[] NAMES = {
            "普通输入", "数字", "电话号码", "时间日期", "密码"
    };
    private boolean[] values;

    @Override
    public void edit(Context context, TLYProperty property,
            TCViewEditableProperty symbol, PropertyEditListener listener) {
        values = new boolean[TYPES.length];
        String propertyName = TLYOperator.getPropertyName(property);
        Object propertyValue = TLYOperator.getPropertyValue(property);
        QiBottomCheckListDialog dialog = QiBottomCheckListDialog.make(context);
        dialog.setTitle("属性-" + propertyName);
        dialog.setItems(NAMES, new QiBottomCheckListDialog.OnItemCheckedListener() {
            @Override
            public void onChecked(boolean checked, int index) {
                values[index] = checked;
            }
        });
        dialog.setPositiveButton("确定", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int type = 0;
                for (int i = 0; i < values.length; i++) {
                    if (values[i]) {
                        type = type | TYPES[i];
                    }
                }
                TLYOperator.setPropertyValue(property, type);
                listener.onSuccess();
                dialog.dismiss();
            }
        });
    }
}
