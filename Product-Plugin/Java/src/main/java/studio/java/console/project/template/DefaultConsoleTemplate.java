package studio.java.console.project.template;

import android.graphics.drawable.Drawable;

import com.rapid.api.project.BaseTemplate;
import com.rapid.api.project.Project;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.file.FileUtils;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.Form;

import java.io.File;
import java.io.IOException;

import studio.java.base.util.ContextLocal;
import studio.java.console.project.JavaConsoleProject;

public class DefaultConsoleTemplate extends BaseTemplate<JavaConsoleProject> implements ConsoleTemplate {
    @Override
    public String getName() {
        return DEFAULT_TEMP_NAME;
    }

    @Override
    public Drawable getPicture() {
        return null;
    }

    @Override
    public String getDefaultProjectName() {
        return DEFAULT_NAME;
    }

    @Override
    public Form getForm() {
        Form messages = new Form();
        messages.addInput(new FormInput(
                FormInput.Kind.STRING,
                KEY_PACKAGE, PACKAGE_NAME,
                PACKAGE_DESC, DEFAULT_PACKAGE
        ));
        return messages;
    }

    @Override
    public void create(JavaConsoleProject project, Form form, Project.OnProjectCreateListener listener) {
        String packageName = form.getInput(KEY_PACKAGE).getStringValue();
        try {
            AssetUtils.unZipAssetsFolder(
                    ContextLocal.currentContext(),
                    "templates/project/java_default/java_default.zip",
                    project.getProjectDir().getAbsolutePath());
            File javaDir = project.getChildFile("src/main/java/${applicationId}");
            //复制到用户包名下
            FileUtils.copyDir(javaDir, project.getChildFile("src/main/java/"
                    + packageName.replace(".", "/")));
            FileUtils.delete(javaDir);
            //替换Main.java
            File mainJavaFile = project.getChildFile("src/main/java/"
                    + packageName.replace('.', '/') + "/Main.java");
            String mainJava = FileUtils.readFile(mainJavaFile);
            FileUtils.writeFile(mainJava.replace("${applicationId}", packageName), mainJavaFile);
            //替换settings.gradle
            String projectName = form.getInput(Project.NAME).getStringValue();
            File gradleFile = project.getChildFile("settings.gradle");
            String gradleContent = FileUtils.readFile(gradleFile);
            FileUtils.writeFile(gradleContent.replace("${projectName}", projectName), gradleFile);
        } catch (IOException e) {
            e.printStackTrace();
            listener.onFail("工程创建失败");
        }
        listener.onSuccess();
    }
}
