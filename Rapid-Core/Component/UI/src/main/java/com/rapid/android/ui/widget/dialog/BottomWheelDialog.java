package com.rapid.android.ui.widget.dialog;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;

import com.cncoderx.wheelview.WheelView;
import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.android.ui.R;

public class BottomWheelDialog extends QiBottomDialog {
    private WheelView wheelView;
    private OnConfirmListener listener;

    public BottomWheelDialog(@NonNull Context context) {
        super(context);
        View contentView = LayoutInflater.from(context).inflate(R.layout.dialog_bottom_wheel, null);
        setContentView(contentView);
        this.wheelView = contentView.findViewById(R.id.dialog_wheel_view);
        setPositiveButton(R.string.dialog_button_ok, v -> {
            dismiss();
            if (listener != null) {
                listener.onConfirm(wheelView.getCurrentIndex());
            }
        });
    }

    public void setEntries(CharSequence... entries) {
        wheelView.setEntries(entries);
    }

    public void setCurrentPosition(int index) {
        wheelView.setCurrentIndex(index);
    }

    public void setOnConfirmListener(OnConfirmListener listener) {
        this.listener = listener;
    }

    public interface OnConfirmListener {
        void onConfirm(int position);
    }
}
