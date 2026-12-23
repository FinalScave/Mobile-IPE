package cn.tiecode.android.project.template;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import com.rapid.api.project.Project;
import com.rapid.util.android.AssetUtils;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.Form;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.foundation.util.ContextLocal;
import cn.tiecode.foundation.util.PackageNameChecker;

/**
 * 老手空工程模板
 */
public class OldDefaultTemplate extends TieAppTemplate {

    @Override
    public String getName() {
        return "空工程模板";
    }

    @Override
    public Drawable getPicture() {
        try {
            AssetManager manager = ContextLocal.currentContext().getAssets();
            InputStream stream = manager.open(
                    "templates/project/android/tieapp_olduser_default/tieapp_old_default.png");
            return BitmapDrawable.createFromStream(stream, "tieapp_old_default.png");
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public String getDefaultProjectName() {
        return DEFAULT_APP_NAME;
    }

    @Override
    public Form getForm() {
        Form messages = new Form();
        messages.addInput(new FormInput(
                FormInput.Kind.STRING, KEY_APP_NAME,
                "软件名称", "软件在桌面上显示的名称", DEFAULT_APP_NAME)
        );
        messages.addInput(new FormInput(
                FormInput.Kind.STRING, KEY_APP_PKG,
                "软件包名", "软件的唯一标识", DEFAULT_APP_PKG)
        );
        return messages;
    }

    @Override
    public void create(TiecodeAppProject project, Form form, Project.OnProjectCreateListener listener) {
        super.create(project, form, listener);
        String packageName = form.getInput(KEY_APP_PKG).getStringValue();
        String checkResult = PackageNameChecker.checkPackageName(packageName);
        if (checkResult != null) {
            listener.onFail(checkResult);
            return;
        }
        try {
            Context context = ContextLocal.currentContext();
            AssetUtils.unZipAssetsFolder(context,
                    "templates/project/android/tieapp_olduser_default/tieapp_old_default.zip",
                    project.getProjectDir().getAbsolutePath());
            File projectBaseLibDir = project.getChildFile(
                    TiecodeProject.LIB_DIR_NAME + File.separator + TiecodeAppProject.BASE_LIB_NAME);
            AssetUtils.unZipAssetsFolder(context,
                    "tiecode-toolchain/android/安卓基本库.tlb", projectBaseLibDir.getPath());
            listener.onSuccess();
        } catch (IOException e) {
            e.printStackTrace();
            listener.onFail("工程创建失败");
        }
    }

}