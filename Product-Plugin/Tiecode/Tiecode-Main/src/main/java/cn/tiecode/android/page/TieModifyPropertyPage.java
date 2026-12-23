package cn.tiecode.android.page;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.qiplat.open.ui.module.button.QiButton;
import com.qiplat.open.ui.module.image.QiRoundImageView;
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog;
import com.rapid.android.ui.app.RapidBackActivity;
import com.rapid.android.ui.widget.input.RapidFormView;
import com.rapid.api.Platform;
import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.api.project.Project;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.TypedFormInput;
import com.rapid.util.android.ContentUtils;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;

import cn.tiecode.R;
import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.model.ConfigModel;

public class TieModifyPropertyPage extends RapidBackActivity {
    private final static String[] OPTIONS = {"从图库选择", "从文件管理器选择"};
    private final static int REQUEST_SELECT_ICON_FROM_GALLERY = 1;

    private TiecodeAppProject project;
    private ConfigModel configModel;
    private Form messages;
    private QiRoundImageView iconView;
    private RapidFormView inputArea;
    private QiButton saveButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize(R.layout.activity_android_property_modify, "修改属性");
    }

    @Override
    protected void initViews() {
        this.iconView = findViewById(R.id.project_property_icon);
        this.inputArea = findViewById(R.id.project_property_input_area);
        this.saveButton = findViewById(R.id.project_property_save);

        this.project = (TiecodeAppProject) Platform.getProject();
        this.configModel = project.configModel;

        iconView.setOnClickListener(v -> selectIcon());
        if (configModel.iconPath != null) {
            Bitmap bitmap = BitmapFactory.decodeFile(configModel.iconPath);
            if (bitmap != null) {
                iconView.setImageBitmap(bitmap);
            }
        }

        inputArea.setForm(buildMessageGroup());

        saveButton.setOnClickListener(v -> {
            saveProperties();
        });
    }

    @SuppressWarnings("deprecation")
    private void selectIcon() {
        QiBottomListDialog dialog = QiBottomListDialog.make(this);
        dialog.setTitle("选择图标");
        dialog.setContentItems(OPTIONS, (parent, view, position, id) -> {
            if (position == 0) {
                ContentUtils.openSystemImagePicker(this, REQUEST_SELECT_ICON_FROM_GALLERY);
            } else {
                openFileSelector(FileSuffixes.PICTURES, path -> {
                    configModel.iconPath = path;
                    iconView.setImageBitmap(BitmapFactory.decodeFile(path));
                });
            }
            dialog.dismiss();
        });
    }

    private Form buildMessageGroup() {
        this.messages = new Form();
        //软件名称
        FormInput nameMsg = new FormInput(
                FormInput.Kind.STRING, ConfigModel.APP_NAME,
                "软件名称", "软件显示在桌面的名称", configModel.appName);
        //软件包名
        FormInput pkgMsg = new FormInput(
                FormInput.Kind.STRING, ConfigModel.PACKAGE,
                "软件包名", "软件的包名", configModel.pkgName);
        //版本号
        FormInput verCodeMsg = new TypedFormInput(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_NORMAL,
                FormInput.Kind.INTEGER, ConfigModel.VERSION_CODE, "版本号",
                "版本号(整数)", configModel.versionCode);
        //版本名称
        FormInput verNameMsg = new FormInput(FormInput.Kind.STRING,
                ConfigModel.VERSION_NAME, "版本名称",
                "版本名称(文本)", configModel.versionName);
        //最低安卓版本
        FormInput minSdkMsg = new TypedFormInput(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_NORMAL,
                FormInput.Kind.INTEGER, ConfigModel.MIN_SDK, "最低安卓版本",
                "安卓版本对应版本号", configModel.minSdk);
        //目标安卓版本
        FormInput targetSdkMsg = new TypedFormInput(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_NORMAL,
                FormInput.Kind.INTEGER, ConfigModel.TARGET_SDK, "目标安卓版本",
                "安卓版本对应版本号", configModel.targetSdk);
        FormInput macroDefinitionsMsg = new FormInput(FormInput.Kind.STRING, ConfigModel.MACRO_DEFINITIONS,
                "宏定义", "每行一个，例如 调试功能=真", configModel.macroDefinitions);
        macroDefinitionsMsg.large = true;
        messages.addInput(nameMsg);
        messages.addInput(pkgMsg);
        messages.addInput(verCodeMsg);
        messages.addInput(verNameMsg);
        messages.addInput(minSdkMsg);
        messages.addInput(targetSdkMsg);
        messages.addInput(macroDefinitionsMsg);
        return messages;
    }

    private void saveProperties() {
        inputArea.collectUserInput(null);
        configModel.appName = messages.getInput(ConfigModel.APP_NAME).getStringValue();
        configModel.pkgName = messages.getInput(ConfigModel.PACKAGE).getStringValue();
        configModel.minSdk = messages.getInput(ConfigModel.MIN_SDK).getIntValue();
        configModel.targetSdk = messages.getInput(ConfigModel.TARGET_SDK).getIntValue();
        configModel.versionCode = messages.getInput(ConfigModel.VERSION_CODE).getIntValue();
        configModel.versionName = messages.getInput(ConfigModel.VERSION_NAME).getStringValue();
        configModel.macroDefinitions = messages.getInput(ConfigModel.MACRO_DEFINITIONS).getStringValue();
        File propertyFile = project.getChildFile(Project.FILE_PROPERTY);
        try {
            configModel.writeJSON(propertyFile);
            Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
            mFinish();
        } catch (JSONException | IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) {
            return;
        }
        if (requestCode == REQUEST_SELECT_ICON_FROM_GALLERY) {
            String picturePath = ContentUtils.getImagePathFromActivityResult(this, data);
            configModel.iconPath = picturePath;
            iconView.setImageBitmap(BitmapFactory.decodeFile(picturePath));
        }
    }
}
