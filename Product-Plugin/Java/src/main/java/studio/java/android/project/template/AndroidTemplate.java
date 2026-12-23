package studio.java.android.project.template;

import com.rapid.api.project.Template;

import studio.java.android.project.AndroidProject;

public interface AndroidTemplate extends Template<AndroidProject> {

    String DEFAULT_NAME = "我的安卓项目";
    String DEFAULT_APP_NAME = "MyApp";
    String DEFAULT_PACKAGE = "com.user.app";

    String KEY_APP_NAME = "app_name";
    String KEY_PACKAGE = "package";
}
