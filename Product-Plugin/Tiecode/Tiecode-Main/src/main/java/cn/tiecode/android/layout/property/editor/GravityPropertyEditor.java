package cn.tiecode.android.layout.property.editor;

import android.content.Context;
import android.view.Gravity;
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
public class GravityPropertyEditor implements PropertyEditor {
    private final static int[] GRAVITIES = {
            Gravity.CENTER,
            Gravity.CENTER_VERTICAL, Gravity.CENTER_HORIZONTAL,
            Gravity.TOP, Gravity.BOTTOM, Gravity.START, Gravity.END,
            Gravity.FILL_VERTICAL, Gravity.FILL_HORIZONTAL, Gravity.FILL
    };
    private final static String[] NAMES = {
            "居中",
            "垂直居中", "水平居中",
            "靠上对齐", "靠下对齐", "靠左对齐", "靠右对齐",
            "垂直拉伸", "水平拉伸", "拉伸"
    };
    private boolean[] values;

    @Override
    public void edit(
            Context context,
            TLYProperty property,
            TCViewEditableProperty symbol,
            PropertyEditListener listener) {
        values = new boolean[GRAVITIES.length];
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
        /*int oldGravity;
        if (property.value == null) {
            oldGravity = Gravity.NO_GRAVITY;
        } else {
            oldGravity = (int) property.value;
        }
        for (int i = 0; i < 5; i++) {
            setChecked(dialog, oldGravity, i);
        }*/
        dialog.setPositiveButton("确定", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int gravity = 0;
                for (int i = 0; i < values.length; i++) {
                    if (values[i]) {
                        gravity = gravity | GRAVITIES[i];
                    }
                }
                TLYOperator.setPropertyValue(property, gravity);
                listener.onSuccess();
                dialog.dismiss();
            }
        });
    }

    private void setChecked(QiBottomCheckListDialog dialog, int gravity, int index) {
        for (int i = 0; i < GRAVITIES.length; i++) {
            boolean hasFlag = true;
            for (int k = 0; k < 32; k++) {
                int m = 1 << k;
                if ((gravity & m) == 0 && (GRAVITIES[i] & m) != 0) {
                    hasFlag = false;
                    break;
                }
            }
            dialog.setChecked(index, hasFlag);
        }
        for (int i = 0; i < NAMES.length; i++) {
            if (dialog.isChecked(i)) {
                for (int k = 0; k < NAMES.length; k++) {
                    boolean sub = true;
                    if (i == k || !dialog.isChecked(k)) {
                        continue;
                    }
                    for (int l = 0; l < 32; l++) {
                        int m = 1 << l;
                        if ((GRAVITIES[k] & m) != 0 && (GRAVITIES[i] & m) == 0) {
                            sub = false;
                            break;
                        }
                    }
                    if (sub) {
                        dialog.setChecked(k, false);
                    }
                }
            }
        }
    }
}
