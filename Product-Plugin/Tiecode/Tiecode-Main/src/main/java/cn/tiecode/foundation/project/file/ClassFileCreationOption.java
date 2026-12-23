package cn.tiecode.foundation.project.file;

import android.app.Activity;

import com.rapid.api.ext.framework.BaseObject;
import com.rapid.api.project.structure.extension.PSObjectCreationForm;
import com.rapid.api.project.structure.extension.PSObjectCreationOption;
import com.rapid.api.project.structure.PSCheckedNewChildObject;
import com.rapid.api.project.structure.PSFile;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;

/**
 * 新建结绳类文件操作
 *
 * @author Scave
 */
public class ClassFileCreationOption extends BaseObject implements PSObjectCreationOption {
    private static final String CLASS_TEXT = "类 %s\n\t\n结束 类";

    @Override
    public String getName() {
        return "新建结绳类";
    }

    @Override
    public Form getForm() {
        Form form = new Form();
        FormInput className = new FormInput(KEY_FILENAME, "类名", "请输入类名");
        className.setValidator(PSObjectCreationForm.getIdentifierValidator());
        form.addInput(className);
        return form;
    }

    @Override
    public void create(PSCheckedNewChildObject parent, Form form, OnCreatePSObjectListener listener) {
        if (!(parent instanceof PSFile)) {
            listener.onFail("当前目录下不可新建文件");
            return;
        }
        PSFile psFile = (PSFile) parent;
        String path = psFile.getFile().getPath();
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }

        String className = PSObjectCreationForm.getFileName(form);
        if (className.endsWith(".t")) {
            className = className.substring(0, className.length() - 2);
        }
        File file = new File(path, className + ".t");
        try {
            if (file.exists()) {
                listener.onFail("文件已存在");
                return;
            }
            if (!file.createNewFile()) {
                listener.onFail("创建失败");
                return;
            }
            writeInitText(file, className);
            listener.onSuccess(new PSFile(file));
        } catch (IOException e) {
            e.printStackTrace();
            listener.onFail(e.getMessage());
        }
    }

    private void writeInitText(File file, String name) throws IOException {
        FileUtils.writeFile(String.format(CLASS_TEXT, name), file);
    }
}
