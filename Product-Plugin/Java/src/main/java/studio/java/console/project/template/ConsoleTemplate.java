package studio.java.console.project.template;

import com.rapid.api.project.Template;

import studio.java.console.project.JavaConsoleProject;

public interface ConsoleTemplate extends Template<JavaConsoleProject> {
    public final static String DEFAULT_NAME = "MyConsoleApp";
    public final static String DEFAULT_PACKAGE = "com.user.console";
    String DEFAULT_TEMP_NAME = "默认模板";
    String PACKAGE_NAME = "程序包名";
    String PACKAGE_DESC = "如com.user.console";
    String KEY_PACKAGE = "package";
}
