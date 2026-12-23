package cn.tiecode.android.layout.property.editor;

import android.content.Context;

import com.qiplat.open.ui.widget.dialog.QiBottomSwitchDialog;
import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog;

import cn.tiecode.api.android.layout.editor.PropertyEditListener;
import cn.tiecode.api.android.layout.editor.PropertyEditor;
import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 默认属性编辑器
 * @author Scave
 */
public class DefaultPropertyEditor implements PropertyEditor {

    @Override
    public void edit(Context context, TLYProperty property,
                     TCViewEditableProperty symbol, PropertyEditListener listener) {
        if ("逻辑型".equals(symbol.type)) {
            switchItem(context, property, listener);
        } else if ("整数".equals(symbol.type)) {
            inputInteger(context, property, listener);
        } else if ("单精度小数".equals(symbol.type)) {
            inputFloat(context, property, listener);
        } else if ("小数".equals(symbol.type)) {
            inputDouble(context, property, listener);
        } else {
            inputString(context, property, listener);
        }
    }

    private void switchItem(Context context, TLYProperty property, PropertyEditListener listener) {
        QiBottomSwitchDialog dialog = QiBottomSwitchDialog.make(context);
        String propertyName = TLYOperator.getPropertyName(property);
        dialog.setTitle("属性-" + propertyName);
        boolean isTrue;
        Object value = TLYOperator.getPropertyValue(property);
        if (value == null) {
            isTrue = false;
        } else {
            isTrue = value.equals(true);
        }
        dialog.setSwitchButton(propertyName, "开关打开为真，否则假", isTrue);
        dialog.setPositiveButton("确定", v -> {
            boolean enabled = dialog.isSwitchChecked();
            TLYOperator.setPropertyValue(property, enabled);
            listener.onSuccess();
            dialog.dismiss();
        });
    }

    private void inputInteger(Context context, TLYProperty property, PropertyEditListener listener) {
        QiBottomTextInputDialog dialog = QiBottomTextInputDialog.make(context);
        String propertyName = TLYOperator.getPropertyName(property);
        Object propertyValue = TLYOperator.getPropertyValue(property);
        dialog.setTitle("属性-" + propertyName);
        dialog.setInputTitle("请输入值(类型 : 整数)");
        dialog.setText(propertyValue == null ? "" : propertyValue + "");
        dialog.setPositiveButton("确定", v -> {
            String text = dialog.getText().trim();
            int value;
            try {
                if (text.startsWith("#")) {
                    value = (int) Long.parseLong(text.substring(1), 16);
                } else if (text.startsWith("0x") || text.startsWith("0X")) {
                    value = (int) Long.parseLong(text.substring(2), 16);
                } else {
                    value = Integer.parseInt(text);
                }
            } catch (Exception e) {
                listener.onFail("输入错误");
                e.printStackTrace();
                return;
            }
            TLYOperator.setPropertyValue(property, value);
            listener.onSuccess();
            dialog.dismiss();
        });
    }

    private void inputDouble(Context context, TLYProperty property, PropertyEditListener listener) {
        QiBottomTextInputDialog dialog = QiBottomTextInputDialog.make(context);
        String propertyName = TLYOperator.getPropertyName(property);
        Object propertyValue = TLYOperator.getPropertyValue(property);
        dialog.setTitle("属性-" + propertyName);
        dialog.setInputTitle("请输入值(类型 : 小数)");
        dialog.setText(propertyValue == null ? "" : propertyValue + "");
        dialog.setPositiveButton("确定", v -> {
            String text = dialog.getText();
            try {
                TLYOperator.setPropertyValue(property, Double.parseDouble(text));
            } catch (Exception e) {
                e.printStackTrace();
                listener.onFail("输入错误");
                return;
            }
            listener.onSuccess();
            dialog.dismiss();
        });
    }

    private void inputFloat(Context context, TLYProperty property, PropertyEditListener listener) {
        QiBottomTextInputDialog dialog = QiBottomTextInputDialog.make(context);
        String propertyName = TLYOperator.getPropertyName(property);
        Object propertyValue = TLYOperator.getPropertyValue(property);
        dialog.setTitle("属性-" + propertyName);
        dialog.setInputTitle("请输入值(类型 : 单精度小数)");
        dialog.setText(propertyValue == null ? "" : propertyValue + "");
        dialog.setPositiveButton("确定", v -> {
            String text = dialog.getText();
            try {
                TLYOperator.setPropertyValue(property, Float.parseFloat(text));
            } catch (Exception e) {
                e.printStackTrace();
                listener.onFail("输入错误");
                return;
            }
            listener.onSuccess();
            dialog.dismiss();
        });
    }

    private void inputString(Context context, TLYProperty property, PropertyEditListener listener) {
        QiBottomTextInputDialog dialog = QiBottomTextInputDialog.make(context);
        String propertyName = TLYOperator.getPropertyName(property);
        Object propertyValue = TLYOperator.getPropertyValue(property);
        dialog.setTitle("属性-" + propertyName);
        dialog.setInputTitle("请输入值(类型 : 文本)");
        dialog.setText(propertyValue == null ? "" : propertyValue + "");
        dialog.setPositiveButton("确定", v -> {
            String text = dialog.getText();
            TLYOperator.setPropertyValue(property, text);
            listener.onSuccess();
            dialog.dismiss();
        });
    }
}
