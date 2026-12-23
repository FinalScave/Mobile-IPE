package cn.tiecode.android.layout.property.editor;

import android.content.Context;
import android.graphics.Color;
import android.view.View;

import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog;
import com.rapid.android.ui.widget.dialog.ColorPickerDialog;

import cn.tiecode.R;
import cn.tiecode.api.android.layout.editor.PropertyEditListener;
import cn.tiecode.api.android.layout.editor.PropertyEditor;
import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 颜色属性编辑器
 * @author Scave
 */
public class ColorPropertyEditor implements PropertyEditor {
    @Override
    public void edit(Context context,
                     TLYProperty property,
                     TCViewEditableProperty symbol,
                     PropertyEditListener listener) {
        String propertyName = TLYOperator.getPropertyName(property);
        Object propertyValue = TLYOperator.getPropertyValue(property);
        QiBottomTextInputDialog dialog = QiBottomTextInputDialog.make(context);
        dialog.setTitle("属性-" + propertyName);
        dialog.setInputTitle("请输入颜色值");
        dialog.setPositiveButton("确定", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = dialog.getText();
                if (!checkColor(text)) {
                    listener.onFail("颜色格式不正确");
                    return;
                }
                TLYOperator.setPropertyValue(property, Color.parseColor(text));
                listener.onSuccess();
                dialog.dismiss();
            }
        });
        dialog.setExtraButton("选择颜色", v -> {
            ColorPickerDialog pickerDialog = new ColorPickerDialog(context);
            pickerDialog.setConfirmButtonText(R.string.dialog_button_ok);
            pickerDialog.setOnColorPickListener((colorInt, colorHex, colorString) -> {
                dialog.setText(colorString);
            });
            pickerDialog.show();
        });
    }

    private boolean checkColor(String color) {
        int length = color.length();
        if (length != 7 && length != 9) {
            return false;
        }
        if (color.charAt(0) != '#') {
            return false;
        }
        return true;
    }
}
