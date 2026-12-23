package com.rapid.android.ui.widget.dialog;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatDialog;

import com.rapid.android.ui.R;

public class CenterPopupDialog {
    private AppCompatDialog dialog;
    private ViewGroup root;
    private ViewGroup bottomRoot;
    private View cancelButton;
    private View confirmButton;

    public CenterPopupDialog(Context context) {
        this.dialog = new AppCompatDialog(context);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.width = WindowManager.LayoutParams.MATCH_PARENT;
        attributes.gravity = Gravity.CENTER;
        window.setContentView(R.layout.dialog_center_popup);
        window.setLayout(-1, -2);

        this.root = window.findViewById(R.id.dialog_center_popup_content);
        this.bottomRoot = window.findViewById(R.id.dialog_center_popup_bottom);
        this.cancelButton = window.findViewById(R.id.dialog_center_popup_cancel);
        this.confirmButton = window.findViewById(R.id.dialog_center_popup_confirm);

        cancelButton.setOnClickListener(v -> {
            dismiss();
        });
        confirmButton.setOnClickListener(v -> {
            dismiss();
        });
    }

    public CenterPopupDialog setContent(View view) {
        root.addView(view);
        return this;
    }

    public CenterPopupDialog setCancelable(boolean cancelable) {
        dialog.setCancelable(cancelable);
        return this;
    }

    public CenterPopupDialog setConfirmClickListener(View.OnClickListener listener) {
        confirmButton.setOnClickListener(listener);
        bottomRoot.setVisibility(View.VISIBLE);
        return this;
    }

    public CenterPopupDialog setCancelClickListener(View.OnClickListener listener) {
        cancelButton.setOnClickListener(listener);
        bottomRoot.setVisibility(View.VISIBLE);
        return this;
    }

    public void show() {
        dialog.show();
    }

    public void dismiss() {
        dialog.dismiss();
    }
}
