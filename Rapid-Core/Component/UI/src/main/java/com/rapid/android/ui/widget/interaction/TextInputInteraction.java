package com.rapid.android.ui.widget.interaction;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.Window;

import com.rapid.api.component.input.TextRequest;
import com.rapid.android.ui.R;
import com.qiplat.open.ui.module.image.QiImageView;
import com.qiplat.open.ui.module.text.QiEditText;
import com.qiplat.open.ui.util.DensityUtils;
import com.rapid.util.android.SoftKeyboardUtils;

public class TextInputInteraction {
    private QiEditText inputView;
    private QiImageView enterButton;
    private TextRequest textInput;
    private Dialog dialog;
    private InputPresentation presentation;
    private int tipCount;

    public TextInputInteraction(Context context) {
        this.dialog = new Dialog(context);
        Window window = dialog.getWindow();
        window.setContentView(R.layout.widget_interaction_input_text);
        window.setBackgroundDrawableResource(R.drawable.bac_card_no_radius);
        window.setGravity(Gravity.TOP);
        window.getAttributes().width = DensityUtils.getDeviceWidthPX(context);

        this.inputView = window.findViewById(R.id.interaction_input_text_edit);
        this.enterButton = window.findViewById(R.id.interaction_input_text_enter);
        enterButton.setOnClickListener(v -> {
            handleEnter();
        });
        dialog.setOnShowListener(dialog -> {
            inputView.requestFocus();
            SoftKeyboardUtils.showInputMethod((Activity) context);
            if (textInput.isTextSelected()) {
                inputView.selectAll();
            }
        });
        dialog.setOnCancelListener(dialog -> {
            if (presentation != null) {
                presentation.onCancel();
            }
        });
        inputView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                tipCount = 0;
            }
        });
    }

    public void setInputPresentation(InputPresentation presentation) {
        this.presentation = presentation;
    }

    public void setTextInput(TextRequest input) {
        this.textInput = input;
        inputView.setHint(input.getPlaceholder());
        if (!TextUtils.isEmpty(input.getDefaultText())) {
            inputView.setText(input.getDefaultText());
        }
    }

    public void show() {
        dialog.show();
    }

    public void dismiss() {
        dialog.dismiss();
    }

    private void handleEnter() {
        String text = inputView.getText().toString();
        if (text.isEmpty()) {
            tipCount = 6;
            blinkInputView();
            return;
        }
        if (presentation != null) {
            presentation.onEnter(text);
        }
    }

    private void blinkInputView() {
        inputView.postDelayed(() -> {
            if (tipCount <= 0) {
                inputView.setBackgroundResource(R.drawable.bac_interaction_input_editor);
                inputView.setTextSize(14f);
            } else if (tipCount % 2 == 0){
                inputView.setBackgroundResource(R.drawable.bac_interaction_input_editor_error);
                inputView.setTextSize(16f);
                blinkInputView();
            } else {
                inputView.setBackgroundResource(R.drawable.bac_interaction_input_editor);
                inputView.setTextSize(14f);
                blinkInputView();
            }
            tipCount--;
        }, 150);
    }

    public interface InputPresentation {
        void onEnter(String text);
        void onCancel();
    }
}
