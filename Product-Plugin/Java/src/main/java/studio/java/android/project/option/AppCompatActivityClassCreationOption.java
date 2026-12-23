package studio.java.android.project.option;

import android.content.Context;

import com.rapid.api.ext.framework.BaseObject;
import com.rapid.api.project.structure.extension.PSObjectCreationForm;
import com.rapid.api.project.structure.extension.PSObjectCreationOption;
import com.rapid.api.project.structure.PSCheckedNewChildObject;
import com.rapid.api.project.structure.PSFile;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.util.file.FileUtils;
import com.rapid.framework.data.replacement.ReplaceableText;

import java.io.File;
import java.io.IOException;

import studio.java.base.util.ContextLocal;

public class AppCompatActivityClassCreationOption extends BaseObject implements PSObjectCreationOption {
    @Override
    public String getName() {
        return "新建AppCompatActivity";
    }

    @Override
    public Form getForm() {
        Form form = new Form();
        FormInput filename = PSObjectCreationForm.createFileNameInput();
        filename.setValidator(PSObjectCreationForm.getIdentifierValidator());
        form.addInput(filename);
        return form;
    }

    @Override
    public void create(PSCheckedNewChildObject parent, Form form, OnCreatePSObjectListener listener) {
        String path = ((PSFile) parent).getFile().getPath();
        String name = PSObjectCreationForm.getFileName(form);
        File file = new File(path, name + ".java");
        if (file.exists()) {
            listener.onFail("文件已存在");
            return;
        }
        try {
            if (!file.createNewFile()) {
                listener.onFail("创建文件失败");
            }
            String parentPath = file.getParent();
            if (parentPath.contains("src/main/java/")) {
                int index = parentPath.indexOf("java/");
                parentPath = parentPath.substring(index + 5);
                parentPath = parentPath.replace("/", ".");
                Context context = ContextLocal.currentContext();
                String filename = "templates/file/appCompatActivityClass.java";
                String text = ReplaceableText.fromAsset(context, filename)
                        .addReplaceContent("${packageName}", parentPath)
                        .addReplaceContent("${className}", name)
                        .replace();
                FileUtils.writeFile(text, file);
            }
            listener.onSuccess(new PSFile(file));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
