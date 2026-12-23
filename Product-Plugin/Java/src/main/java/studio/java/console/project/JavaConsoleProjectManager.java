package studio.java.console.project;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.project.TypeDescription;
import com.rapid.util.android.ContextUtils;

import studio.java.R;
import studio.java.base.project.JavaProjectManager;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.template.DefaultConsoleTemplate;

import java.io.File;

public class JavaConsoleProjectManager extends JavaProjectManager<JavaConsoleProject> {
    public final static String TYPE = "Java控制台工程";
    public final static String TYPE_ID = "std.java.console";

    public JavaConsoleProjectManager() {
        super();
        addTemplate(new DefaultConsoleTemplate());
    }

    @Override
    public String getIdentifier() {
        return TYPE_ID;
    }

    @Override
    public TypeDescription getTypeDescription() {
        Context context = ContextLocal.currentContext();
        Drawable drawable = ContextUtils.getDrawable(context, R.drawable.ic_java);
        return new TypeDescription(TYPE, TypeDescription.CONSOLE, drawable);
    }

    @Override
    public JavaConsoleProject newProject() {
        return new JavaConsoleProject();
    }

    @Override
    public boolean isProjectDir(File dir) {
        if (!new File(dir, "build.gradle").exists()) {
            return false;
        }
        if (!new File(dir, "settings.gradle").exists()) {
            return false;
        }
        if (!new File(dir, "src").exists()) {
            return false;
        }
        return true;
    }
}
