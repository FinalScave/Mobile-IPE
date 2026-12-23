package studio.java.android.project.option;

import android.widget.Toast;

import com.rapid.api.project.structure.PSCheckedNewChildObject;
import com.rapid.api.project.structure.PSFile;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.replacement.ReplaceableText;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;

import studio.java.base.project.option.AbstractCreationOption;

public class ModuleCreationOption extends AbstractCreationOption {
    private final static String KEY_MODULE_PKG = "module_ns";

    @Override
    public String getName() {
        return "新建模块";
    }

    @Override
    public Form getForm() {
        Form form = new Form();
        //模块名
        FormInput moduleNameFormInput = new FormInput(
                KEY_FILENAME, "模块名", "请输入模块的名称");
        //包名
        FormInput modulePkgFormInput = new FormInput(
                KEY_MODULE_PKG, "包名", "请输入模块的包名");
        form.addInput(moduleNameFormInput);
        form.addInput(modulePkgFormInput);
        return form;
    }

    @Override
    public void create(PSCheckedNewChildObject parent, Form form, OnCreatePSObjectListener listener) {
        String moduleName = form.getInput(KEY_FILENAME).getStringValue();
        String modulePkg = form.getInput(KEY_MODULE_PKG).getStringValue();
        if (checkNameIsEmpty(moduleName)) {
            return;
        }
        File dir = ((PSFile) parent).getFile();
        File file = new File(dir, moduleName);
        if (file.exists()) {
            Toast.makeText(getActivity(), "文件夹已经存在", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!file.mkdir()) {
            Toast.makeText(getActivity(), "创建文件夹失败", Toast.LENGTH_SHORT).show();
            return;
        }
        writeFiles(file, moduleName, modulePkg, listener);
    }

    private void writeFiles(File dir, String moduleName, String modulePkg, OnCreatePSObjectListener listener) {
        try {
            AssetUtils.unZipAssetsFolder(
                    getApplicationContext(),
                    "templates/project/android_module/android_module.zip",
                    dir.getPath()
            );
            //替换AndroidManifest.xml
            File manifestFile = new File(dir, "src/main/AndroidManifest.xml");
            ReplaceableText.fromFile(manifestFile)
                    .addReplaceContent("${applicationId}", modulePkg)
                    .writeToFile(manifestFile);
            //替换Library.java
            String pkgPath = modulePkg.replace('.', '/');
            File javaDir = new File(dir, "src/main/java/${applicationId}");
            File targetDir = new File(dir, "src/main/java/" + pkgPath);
            FileUtils.copyDir(javaDir, targetDir);
            FileUtils.delete(javaDir);
            File javaFile = new File(targetDir, "Library.java");
            ReplaceableText.fromFile(javaFile)
                    .addReplaceContent("${applicationId}", modulePkg)
                    .writeToFile(javaFile);
            //根工程settings.gradle include项目
            File gradleFile = getProject().getChildFile("settings.gradle");
            ReplaceableText.fromFile(gradleFile)
                    .appendLine("include ':" + moduleName + "'")
                    .writeToFile(gradleFile);
            listener.onSuccess(new PSFile(dir));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
