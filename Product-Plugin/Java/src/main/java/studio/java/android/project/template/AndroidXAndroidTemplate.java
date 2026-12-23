package studio.java.android.project.template;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.Platform;
import com.rapid.api.project.BaseTemplate;
import com.rapid.api.project.Project;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.android.ContextUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;

import studio.java.R;
import studio.java.android.project.AndroidProject;
import studio.java.base.util.ContextLocal;

public class AndroidXAndroidTemplate extends BaseTemplate<AndroidProject> implements AndroidTemplate {
    @Override
    public String getName() {
        return "AndroidX模板";
    }

    @Override
    public Drawable getPicture() {
        return ContextUtils.getDrawable(
                Platform.getActivity(),
                R.drawable.template_android_default
        );
    }

    @Override
    public String getDefaultProjectName() {
        return DEFAULT_NAME;
    }

    @Override
    public Form getForm() {
        Form messages = new Form();
        messages.addInput(new FormInput(
                FormInput.Kind.STRING, KEY_APP_NAME,
                "软件名称", "软件安装时显示在桌面的名称", DEFAULT_APP_NAME
        ));
        messages.addInput(new FormInput(
                FormInput.Kind.STRING, KEY_PACKAGE,
                "软件包名", "如com.user.app", DEFAULT_PACKAGE
        ));
        return messages;
    }

    @Override
    public void create(AndroidProject project, Form form, Project.OnProjectCreateListener listener) {
        String packageName = form.getInput(KEY_PACKAGE).getStringValue();
        try {
            Context context = ContextLocal.currentContext();
            AssetUtils.unZipAssetsFolder(
                    context,
                    "templates/project/android_androidx/android_androidx.zip",
                    project.getProjectDir().getAbsolutePath());
            //替换build.gradle
            File gradleFile = project.getChildFile("app/build.gradle");
            String gradle = FileUtils.readFile(gradleFile);
            FileUtils.writeFile(gradle.replace("${applicationId}", packageName), gradleFile);
            //替换AndroidManifest.xml
            File manifestFile = project.getChildFile("app/src/main/AndroidManifest.xml");
            String manifest = FileUtils.readFile(manifestFile);
            FileUtils.writeFile(manifest.replace("${applicationId}", packageName), manifestFile);
            //替换strings.xml
            File stringsFile = project.getChildFile("app/src/main/res/values/strings.xml");
            String strings = FileUtils.readFile(stringsFile);
            String appName = form.getInput(KEY_APP_NAME).getStringValue();
            FileUtils.writeFile(strings.replace("${appName}", appName), stringsFile);
            //替换MainActivity.java
            File javaDir = project.getChildFile("app/src/main/java/${applicationId}");
            FileUtils.copyDir(javaDir, project.getChildFile("app/src/main/java/"
                    + packageName.replace(".", "/")));
            FileUtils.delete(javaDir);
            File mainJavaFile = project.getChildFile("app/src/main/java/"
                    + packageName.replace('.', '/') + "/MainActivity.java");
            String mainJava = FileUtils.readFile(mainJavaFile);
            FileUtils.writeFile(mainJava.replace("${applicationId}", packageName), mainJavaFile);
            //替换settings.gradle
            String projectName = form.getInput(Project.NAME).getStringValue();
            File settingGradleFile = project.getChildFile("settings.gradle");
            String settingContent = FileUtils.readFile(settingGradleFile);
            FileUtils.writeFile(settingContent.replace("${projectName}", projectName), settingGradleFile);
            listener.onSuccess();
        } catch (IOException e) {
            e.printStackTrace();
            listener.onFail("工程创建失败");
        }
    }
}
