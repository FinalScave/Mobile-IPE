package com.qiplat.open.ui.widget.input;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.SeekBar;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.qiplat.open.ui.R;
import com.qiplat.open.ui.module.text.QiEditText;
import com.qiplat.open.ui.module.text.QiTextView;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

/**
 * 进度输入框
 * @author Scave
 */
public class QiProgressInputField extends LinearLayoutCompat {
    @IntDef(value = {MODE_INT, MODE_FLOAT}, flag = false)
    @Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.LOCAL_VARIABLE})
    public @interface ValueMode {
    }
    public final static int MODE_INT = 0;
    public final static int MODE_FLOAT = 1;
    private QiTextView titleView;
    private QiEditText editView;
    private AppCompatSeekBar seekBar;
    private float scale = 1;
    private SeekBar.OnSeekBarChangeListener listener;
    @ValueMode
    private int valueMode = MODE_INT;

    public QiProgressInputField(@NonNull Context context) {
        super(context);
        initView(context, null);
    }

    public QiProgressInputField(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context, attrs);
    }

    public QiProgressInputField(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context, attrs);
    }

    private void initView(Context context, AttributeSet attrs) {
        LayoutInflater.from(context).inflate(R.layout.widget_progress_input, this, true);
        titleView = findViewById(R.id.progress_input_title);
        editView = findViewById(R.id.progress_input_edit);
        seekBar = findViewById(R.id.progress_input_seekbar);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                String progressText;
                if (valueMode == MODE_INT) {
                    progressText = String.valueOf(computeIntProgress(progress));
                } else {
                    progressText = String.valueOf(computeFloatProgress(progress));
                }
                editView.setText(progressText);
                if (listener != null) {
                    listener.onProgressChanged(seekBar, progress, fromUser);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                if (listener != null) {
                    listener.onStartTrackingTouch(seekBar);
                }
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (listener != null) {
                    listener.onStopTrackingTouch(seekBar);
                }
            }
        });
        if (attrs != null) {
            TypedArray typeArray = context.obtainStyledAttributes(attrs, R.styleable.ProgressInputField);
            String title = typeArray.getString(R.styleable.ProgressInputField_progress_input_title);
            String hint = typeArray.getString(R.styleable.ProgressInputField_progress_input_hint);
            boolean editable = typeArray.getBoolean(R.styleable.ProgressInputField_progress_input_editable, true);
            int currProgress = typeArray.getInt(R.styleable.ProgressInputField_progress_input_current, 0);
            int maxProgress = typeArray.getInt(R.styleable.ProgressInputField_progress_input_max, 100);
            titleView.setText(title);
            editView.setHint(hint);
            editView.setEnabled(editable);
            seekBar.setProgress(currProgress);
            seekBar.setMax(maxProgress);
            typeArray.recycle();
        }
    }

    public float getScale() {
        return scale;
    }

    public void setScale(float scale) {
        this.scale = scale;
    }

    public String getTitle() {
        return titleView.getText().toString();
    }

    public void setTitle(String title) {
        titleView.setText(title);
    }

    public String getHint() {
        return editView.getHint().toString();
    }

    public void setHint(String hint) {
        editView.setHint(hint);
    }

    public String getText() {
        return editView.getText().toString();
    }

    public void setEditSize(float size) {
        editView.setTextSize(size);
    }

    public void setEditable(boolean editable) {
        editView.setEnabled(editable);
    }

    public AppCompatEditText getEditView() {
        return editView;
    }

    public float getProgress() {
        return Float.parseFloat(editView.getText().toString());
    }

    public void setProgress(int progress) {
        seekBar.setProgress(progress);
    }

    public void setMaxProgress(int maxProgress) {
        seekBar.setMax(maxProgress);
    }

    public void setSeekBarListener(SeekBar.OnSeekBarChangeListener listener) {
        this.listener = listener;
    }

    public void setValueMode(@ValueMode int valueMode) {
        this.valueMode = valueMode;
    }

    private int computeIntProgress(int progress) {
        if (scale == 1) {
            return progress;
        }
        return (int) (progress / scale);
    }

    private float computeFloatProgress(int progress) {
        if (scale == 1) {
            return progress;
        }
        return progress / scale;
    }
}
