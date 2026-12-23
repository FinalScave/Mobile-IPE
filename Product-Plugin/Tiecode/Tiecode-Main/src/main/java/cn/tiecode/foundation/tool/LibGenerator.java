package cn.tiecode.foundation.tool;

import android.content.Context;

import androidx.annotation.NonNull;

import com.rapid.android.ui.widget.dialog.BottomFormDialog;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.util.file.FileUtils;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.Form;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import cn.tiecode.android.project.TiecodeAppProjectManager;
import cn.tiecode.foundation.project.TieLibKeys;
import cn.tiecode.foundation.project.TieLibrary;
import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.html.project.TiecodeHtmlProjectManager;

/**
 * 绳包生成器
 * @author Scave
 */
public final class LibGenerator {
    private final Context context;
    private final TiecodeProject project;
    private final Logger logger;

    public LibGenerator(Context context, TiecodeProject project) {
        this.context = context;
        this.project = project;
        this.logger = project.getLogger();
    }

    public void genLib(OnGenerateListener listener) {
        showGenLibDialog(listener);
    }

    //==================================== 生成绳包功能封装
    private void showGenLibDialog(OnGenerateListener listener) {
        Form messages = new Form();
        String name = project.getName();
        String versionName = "1.0";
        String desc = "";
        String author = "";
        String contact = "";
        //读取缓存信息
        File file = project.getChildFile(TieLibKeys.LIB_PROPERTY_FILE);
        if (file.exists()) {
            try {
                TieLibrary library = TieLibrary.readFromDir(project.getProjectDir());
                name = library.name;
                versionName = library.version;
                desc = library.description;
                author = library.author;
                contact = library.contact;
            } catch (IOException | JSONException e) {
                e.printStackTrace();
            }
        }
        messages.addInput(new FormInput(
                FormInput.Kind.STRING, TieLibKeys.LIB_NAME,
                "绳包名称", "绳包输出的名称", name));
        messages.addInput(new FormInput(
                FormInput.Kind.STRING, TieLibKeys.LIB_VERSION,
                "绳包版本", "绳包的版本名称", versionName));
        messages.addInput(new FormInput(
                FormInput.Kind.STRING, TieLibKeys.LIB_DESC,
                "绳包描述", "绳包的相关描述信息", desc));
        messages.addInput(new FormInput(
                FormInput.Kind.STRING, TieLibKeys.LIB_AUTHOR,
                "绳包作者", "绳包的作者信息", author));
        messages.addInput(new FormInput(
                FormInput.Kind.STRING, TieLibKeys.LIB_CONTACT,
                "联系方式", "您的联系方式", contact));
        BottomFormDialog dialog = BottomFormDialog.make(context);
        dialog.setTitle("输入绳包信息");
        dialog.setForm(messages);
        dialog.setPositiveButton("生成", new BottomFormDialog.OnCommitListener() {
            @Override
            public void onCommit(@NonNull Form messages) {
                listener.onStart();
                genLibJSON(project, messages);
                TieLibBuilder builder = new TieLibBuilder(project, logger);
                builder.build((state, executionTimeMs) -> {
                    if (state == ExecutorResult.SUCCESS) {
                        logger.info("绳包制作完毕");
                    } else {
                        logger.error("绳包制作失败");
                    }
                    listener.onFinish();
                });
                dialog.dismiss();
            }
        });
    }

    private void genLibJSON(final TiecodeProject project, final Form messages) {
        try {
            File file = project.getChildFile(TieLibKeys.LIB_PROPERTY_FILE);
            TieLibrary library = new TieLibrary();
            library.name = messages.getInput(TieLibKeys.LIB_NAME).getStringValue();
            library.version = messages.getInput(TieLibKeys.LIB_VERSION).getStringValue();
            library.description = messages.getInput(TieLibKeys.LIB_DESC).getStringValue();
            library.author = messages.getInput(TieLibKeys.LIB_AUTHOR).getStringValue();
            library.contact = messages.getInput(TieLibKeys.LIB_CONTACT).getStringValue();
            switch (project.getPlatform()) {
                case HTML:
                    library.project = TiecodeHtmlProjectManager.ID;
                    break;
                default:
                    library.project = TiecodeAppProjectManager.ID;
                    break;
            }
            File libDir = project.getChildFile(TieLibKeys.PROJECT_LIB_DIR);
            File[] subDirs = libDir.listFiles();
            if (subDirs != null) {
                List<String> dependencies = new ArrayList<>();
                for (File subDir : subDirs) {
                    dependencies.add(subDir.getName());
                }
                library.dependencies = dependencies;
            }
            FileUtils.writeFile(library.toJSONObject().toString(), file);
        } catch (JSONException | IOException e) {
            e.printStackTrace();
        }
    }

    public interface OnGenerateListener {
        void onStart();
        void onFinish();
    }
}
