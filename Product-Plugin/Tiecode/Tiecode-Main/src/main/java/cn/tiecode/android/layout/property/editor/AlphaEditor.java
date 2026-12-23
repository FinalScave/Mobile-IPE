package cn.tiecode.android.layout.property.editor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.SeekBar;

import androidx.appcompat.widget.AppCompatSeekBar;

import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.qiplat.open.ui.widget.input.QiTextInputField;

import cn.tiecode.R;
import cn.tiecode.api.android.layout.editor.PropertyEditListener;
import cn.tiecode.api.android.layout.editor.PropertyEditor;
import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 透明度属性编辑
 * @author Scave
 */
public class AlphaEditor implements PropertyEditor {
    @Override
    public void edit(Context context, TLYProperty property, TCViewEditableProperty symbol, PropertyEditListener listener) {
        //加载视图
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_property_alpha_edit, null);
        QiTextInputField inputField = view.findViewById(R.id.input_alpha_value);
        View testView = view.findViewById(R.id.test_alpha_value);
        AppCompatSeekBar seekBar = view.findViewById(R.id.seekbar_alpha_value);
        seekBar.setMax(100);
        String propertyName = TLYOperator.getPropertyName(property);
        Object propertyValue = TLYOperator.getPropertyValue(property);
        float alpha = (propertyValue == null )
                ? 1.0f
                : Float.parseFloat(String.valueOf(propertyValue));
        inputField.setText(propertyValue == null ? "" : propertyValue + "");
        testView.setAlpha(alpha);
        seekBar.setProgress((int) (alpha * 100));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float value = progress * 1.0f / 100;
                inputField.setText(String.valueOf(value));
                testView.setAlpha(value);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
        //显示对话框
        QiBottomDialog dialog = QiBottomDialog.make(context);
        dialog.setTitle("属性-" + propertyName);
        dialog.setContentView(view);
        dialog.setPositiveButton("确定", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = inputField.getText();
                try {
                    TLYOperator.setPropertyValue(property, Float.parseFloat(text));
                } catch (Exception e) {
                    e.printStackTrace();
                    listener.onFail("输入错误");
                    return;
                }
                listener.onSuccess();
                dialog.dismiss();
            }
        });
    }
}
