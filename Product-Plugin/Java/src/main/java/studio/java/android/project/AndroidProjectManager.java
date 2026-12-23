package studio.java.android.project;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.project.TypeDescription;
import com.rapid.util.android.ContextUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;

import studio.java.R;
import studio.java.android.project.option.AppCompatActivityClassCreationOption;
import studio.java.android.project.option.CommonActivityClassCreationOption;
import studio.java.android.project.option.ModuleCreationOption;
import studio.java.android.project.template.AndroidXAndroidTemplate;
import studio.java.android.project.template.DefaultAndroidTemplate;
import studio.java.base.project.JavaProjectManager;
import studio.java.base.util.ContextLocal;

public class AndroidProjectManager extends JavaProjectManager<AndroidProject> {
    public static final String TYPE = "标准安卓工程";
    public static final String TYPE_ID = "std.android";

    public AndroidProjectManager() {
        super();
        addTemplate(new DefaultAndroidTemplate());
        addTemplate(new AndroidXAndroidTemplate());
        fileManager.addPSObjectCreationOption(new ModuleCreationOption());
        fileManager.addPSObjectCreationOption(new CommonActivityClassCreationOption());
        fileManager.addPSObjectCreationOption(new AppCompatActivityClassCreationOption());
    }

    @Override
    public String getIdentifier() {
        return TYPE_ID;
    }

    @Override
    public TypeDescription getTypeDescription() {
        Context context = ContextLocal.currentContext();
        Drawable drawable = ContextUtils.getDrawable(context, R.drawable.ic_android_app);
        return new TypeDescription(TYPE, TypeDescription.APPLICATION, drawable);
    }

    @Override
    public AndroidProject newProject() {
        return new AndroidProject();
    }

    @Override
    public boolean isProjectDir(File dir) {
        if (!new File(dir, "settings.gradle").exists()) {
            return false;
        }
        File file = new File(dir, "build.gradle");
        if (!file.exists()) {
            return false;
        }
        try {
            String content = FileUtils.readFile(file);
            return content.contains("com.android");
        } catch (IOException e) {
            e.printStackTrace();
        }
        return true;
    }
}
