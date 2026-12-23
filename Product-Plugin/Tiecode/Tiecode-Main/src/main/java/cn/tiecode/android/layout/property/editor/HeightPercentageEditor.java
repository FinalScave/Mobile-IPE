package cn.tiecode.android.layout.property.editor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;

import androidx.appcompat.widget.AppCompatSeekBar;

import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.qiplat.open.ui.widget.input.QiTextInputField;
import com.rapid.util.math.Numbers;

import cn.tiecode.R;
import cn.tiecode.android.layout.util.ScreenUtils;
import cn.tiecode.api.android.layout.editor.PropertyEditListener;
import cn.tiecode.api.android.layout.editor.PropertyEditor;
import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 高度比例属性编辑
 * @author Scave
 */
public class HeightPercentageEditor implements PropertyEditor {
    @Override
    public void edit(Context context, TLYProperty property, TCViewEditableProperty symbol, PropertyEditListener listener) {
        int screenHeight = ScreenUtils.getScreenHeightExcludeNavBarAndStatusBar(context);
        //加载视图
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_property_height_edit, null);
        QiTextInputField inputField = view.findViewById(R.id.input_height_percentage);
        View testView = view.findViewById(R.id.test_height_percentage);
        AppCompatSeekBar seekBar = view.findViewById(R.id.seekbar_height_percentage);
        seekBar.setMax(100);
        String propertyName = TLYOperator.getPropertyName(property);
        Object propertyValue = TLYOperator.getPropertyValue(property);
        double p = propertyValue == null ? 0 : (double) propertyValue;
        inputField.setText(propertyValue == null ? "" : propertyValue + "");
        ViewGroup.LayoutParams params = testView.getLayoutParams();
        params.height = (int) (screenHeight * p);
        testView.setLayoutParams(params);
        seekBar.setProgress((int) (p * 100));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float percentage = progress * 1.0f / 100;
                double value = Numbers.getDouble(percentage, 4);
                inputField.setText(String.valueOf(value));
                ViewGroup.LayoutParams params = testView.getLayoutParams();
                params.height = (int) (screenHeight * value);
                testView.setLayoutParams(params);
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
        dialog.setTitle("属性-高度比例");
        dialog.setContentView(view);
        dialog.setPositiveButton("确定", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = inputField.getText();
                try {
                    TLYOperator.setPropertyValue(property, Numbers.getDouble(text, 4));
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
