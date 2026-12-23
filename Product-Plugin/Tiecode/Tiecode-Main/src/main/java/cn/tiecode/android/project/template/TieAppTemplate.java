package cn.tiecode.android.project.template;

import com.rapid.api.project.BaseTemplate;
import com.rapid.api.project.Project;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.compiler.foundation.TCSourceVersion;

public abstract class TieAppTemplate extends BaseTemplate<TiecodeAppProject> {
    public final static String DEFAULT_APP_NAME = "我的应用";
    public final static String DEFAULT_APP_PKG = "我的.安卓.应用";
    public final static String KEY_APP_NAME = "app_name";
    public final static String KEY_APP_PKG = "app_pkg";
    public final static String KEY_PROJECT_VERSION = "project_version";
    public final static String KEY_SOURCE_VERSION = "source_version";

    @Override
    public void create(TiecodeAppProject project, Form form, Project.OnProjectCreateListener listener) {
        form.addInput(new FormInput(FormInput.Kind.INTEGER, KEY_SOURCE_VERSION, "源码版本", "源码版本", TCSourceVersion.VERSION_4_7.getValue()));
        form.addInput(new FormInput(FormInput.Kind.INTEGER, KEY_PROJECT_VERSION, "工程版本", "工程版本", TiecodeAppProject.VERSION_2));
    }
}
