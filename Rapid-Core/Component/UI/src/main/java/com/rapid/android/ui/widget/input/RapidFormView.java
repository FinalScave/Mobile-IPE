package com.rapid.android.ui.widget.input;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.rapid.android.ui.widget.setting.TextSwitchItemView;
import com.qiplat.open.ui.module.layout.QiLinearLayout;
import com.qiplat.open.ui.util.DensityUtils;
import com.qiplat.open.ui.util.ToStringConverter;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.OptionFormInput;
import com.rapid.framework.data.form.PasswordFormInput;
import com.rapid.framework.data.form.TypedFormInput;

/**
 * 表单输入区域
 *
 * @author Scave
 */
public class RapidFormView extends ScrollView {
    private Context context;
    private QiLinearLayout rootView;
    private Form form;

    public RapidFormView(Context context) {
        this(context, null);
    }

    public RapidFormView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public RapidFormView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView();
    }

    private void initView() {
        this.rootView = new QiLinearLayout(context);
        rootView.setOrientation(LinearLayoutCompat.VERTICAL);
        addView(rootView, -1, -1);
    }

    /**
     * 设置需填写的表单
     *
     * @param form 信息组
     */
    public void setForm(Form form) {
        this.form = form;
        this.rootView.removeAllViews();
        if (form == null) {
            return;
        }
        //初始化信息填写控件
        for (FormInput formInput : form.getInputs()) {
            if (formInput instanceof PasswordFormInput) {
                addPasswordInputView(formInput);
                continue;
            }
            switch (formInput.getKind()) {
                case OPTIONS:
                    addOptionsView(formInput);
                    break;
                case BOOLEAN:
                    addSwitchView(formInput);
                    break;
                default:
                    addTextInputView(formInput);
                    break;
            }
        }
    }

    /**
     * 收集用户输入
     */
    public void collectUserInput(OnCollectFormInputListener listener) {
        boolean pass = true;
        for (int i = 0, count = rootView.getChildCount(); i < count; i++) {
            View view = rootView.getChildAt(i);
            if (view instanceof TextInputField) {
                TextInputField field = (TextInputField) view;
                FormInput formInput = form.getInput(field.getKey());
                String text = field.getText();
                Object value;
                if (formInput.getKind() == FormInput.Kind.INTEGER) {
                    value = Integer.parseInt(text);
                } else if (formInput.getKind() == FormInput.Kind.BOOLEAN) {
                    value = Boolean.parseBoolean(text);
                } else {
                    value = text;
                }
                formInput.setValue(value);
                if (!validateInput(formInput, listener)) {
                    pass = false;
                    break;
                }
            } else if (view instanceof PasswordInputField) {
                PasswordInputField field = (PasswordInputField) view;
                FormInput formInput = form.getInput(field.getKey());
                String text = field.getText();
                Object value;
                if (formInput.getKind() == FormInput.Kind.INTEGER) {
                    value = Integer.parseInt(text);
                } else if (formInput.getKind() == FormInput.Kind.BOOLEAN) {
                    value = Boolean.parseBoolean(text);
                } else {
                    value = text;
                }
                formInput.setValue(value);
                if (!validateInput(formInput, listener)) {
                    pass = false;
                    break;
                }
            } else if (view instanceof TextSwitchItemView) {
                TextSwitchItemView switchItemView = (TextSwitchItemView) view;
                FormInput formInput = form.getInput(switchItemView.getKey());
                formInput.setValue(switchItemView.isButtonChecked());
                if (!validateInput(formInput, listener)) {
                    pass = false;
                    break;
                }
            } else if (view instanceof OptionInputField) {
                OptionInputField itemView = (OptionInputField) view;
                OptionFormInput formInput = (OptionFormInput) form.getInput(itemView.getKey());
                int index = itemView.getSelection();
                formInput.setUserOption(formInput.getOptions()[index]);
                if (!validateInput(formInput, listener)) {
                    pass = false;
                    break;
                }
            }
        }
        if (pass && listener != null) {
            listener.onValidatePass();
        }
    }

    private boolean validateInput(FormInput formInput, OnCollectFormInputListener listener) {
        if (formInput.getValidator() == null) {
            return true;
        }
        String msg = formInput.getValidator().validate(formInput);
        if (msg != null) {
            if (listener != null) {
                listener.onValidateError(msg);
            }
            return false;
        }
        return true;
    }

    private void addOptionsView(FormInput formInput) {
        OptionInputField view = new OptionInputField(context);
        view.setBackground(null);
        view.setKey(formInput.getKey());
        view.setTitle(formInput.getName());
        OptionFormInput optionMessage = (OptionFormInput) formInput;
        view.addItems(optionMessage.getOptions(), new ToStringConverter<FormInput>() {
            @NonNull
            @Override
            public String convert(FormInput item) {
                return item.getName();
            }
        });
        view.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                FormInput option = optionMessage.getOptions()[i];
                optionMessage.setUserOption(option);
                optionMessage.setValue(option.getValue());
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        rootView.addView(view);
    }

    private void addSwitchView(FormInput formInput) {
        TextSwitchItemView view = new TextSwitchItemView(context);
        view.setKey(formInput.getKey());
        view.setTitle(formInput.getName());
        view.setDescription(formInput.getDescription());
        Object defaultValue = formInput.getValue();
        if (defaultValue != null) {
            view.setButtonChecked((Boolean) defaultValue);
        }
        rootView.addView(view);
    }

    private void addTextInputView(FormInput formInput) {
        TextInputField view = new TextInputField(context);
        view.setKey(formInput.getKey());
        view.setTitle(formInput.getName());
        view.setHint(formInput.getDescription());
        Object defaultValue = formInput.getValue();
        if (defaultValue != null) {
            view.setText(String.valueOf(defaultValue));
        }
        if (formInput.isLarge()) {
            view.setEditHeight(DensityUtils.dipToPx(context, 270));
            view.setEditSize(14f);
        }
        if (formInput instanceof TypedFormInput) {
            view.setInputType(((TypedFormInput) formInput).getInputType());
        }
        rootView.addView(view);
    }

    private void addPasswordInputView(FormInput formInput) {
        PasswordInputField view = new PasswordInputField(context);
        view.setKey(formInput.getKey());
        view.setTitle(formInput.getName());
        view.setHint(formInput.getDescription());
        Object defaultValue = formInput.getValue();
        if (defaultValue != null) {
            view.setText(String.valueOf(defaultValue));
        }
        if (formInput.isLarge()) {
            view.setEditHeight(DensityUtils.dipToPx(context, 270));
            view.setEditSize(14f);
        }
        rootView.addView(view);
    }

    public interface OnCollectFormInputListener {
        void onValidatePass();
        void onValidateError(String message);
    }
}
