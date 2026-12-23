package cn.tiecode.html.project.template;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.project.Project;
import com.rapid.util.android.AssetUtils;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.Form;

import java.io.File;
import java.io.IOException;

import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.foundation.util.ContextLocal;
import cn.tiecode.html.project.TiecodeHtmlProject;

/**
 * 空工程模板
 */
public class DefaultTemplate extends TiecodeHtmlTemplate {

    @Override
    public String getName() {
        return "空工程模板";
    }

    @Override
    public Drawable getPicture() {
        return null;
    }

    @Override
    public String getDefaultProjectName() {
        return DEFAULT_PAGE_NAME;
    }

    @Override
    public Form getForm() {
        Form messages = new Form();
        messages.addInput(new FormInput(
                FormInput.Kind.STRING, KEY_PAGE_NAME,
                "网页名称", "网站的名称", DEFAULT_PAGE_NAME)
        );
        return messages;
    }

    @Override
    public void create(TiecodeHtmlProject project, Form form, Project.OnProjectCreateListener listener) {
        try {
            Context context = ContextLocal.currentContext();
            AssetUtils.unZipAssetsFolder(context,
                    "templates/project/webpage/webpage_default/webpage_default.zip",
                    project.getProjectDir().getAbsolutePath());
            File projectBaseLibDir = project.getChildFile(
                    TiecodeProject.LIB_DIR_NAME + File.separator + TiecodeHtmlProject.BASE_LIB_NAME);
            AssetUtils.unZipAssetsFolder(context,
                    "tiecode-toolchain/webpage/网页基本库.tlb", projectBaseLibDir.getPath());
            listener.onSuccess();
        } catch (IOException e) {
            e.printStackTrace();
            listener.onFail("工程创建失败");
        }
    }

}