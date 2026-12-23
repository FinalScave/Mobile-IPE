package com.rapid.api.project.structure.extension;

import static com.rapid.util.android.LocaleUtils.isChinese;

import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;

public class PSObjectCreationForm {
    private final static String DESCRIPTION = isChinese() ? "请输入文件名" : "Please input file name";

    public static Form createDefault() {
        Form form = new Form();
        form.addInput(new FormInput(PSObjectCreationOption.KEY_FILENAME, "", DESCRIPTION));
        return form;
    }

    public static FormInput createFileNameInput() {
        return new FormInput(PSObjectCreationOption.KEY_FILENAME, "", DESCRIPTION);
    }

    public static String getFileName(Form form) {
        return form.getInput(PSObjectCreationOption.KEY_FILENAME).getStringValue();
    }

    public static FormInput.Validator getIdentifierValidator() {
        return input -> {
            String text = input.getStringValue();
            if (text.trim().isEmpty()) {
                return "名称不能为空";
            }
            if (!Character.isJavaIdentifierStart(text.charAt(0))) {
                return "名称必须为合法标识符";
            }
            return null;
        };
    }
}
