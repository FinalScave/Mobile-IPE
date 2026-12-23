package studio.java.console.project.config;

import com.rapid.api.project.component.running.TaskRunConfiguration;
import studio.java.api.project.JavaProject;
import studio.java.console.project.JavaConsoleProject;

import java.util.ArrayList;
import java.util.List;

public abstract class JavaRunConfig extends TaskRunConfiguration {
    protected JavaConsoleProject rootProject;

    public JavaRunConfig(JavaConsoleProject rootProject) {
        this.rootProject = rootProject;
    }

    public List<JavaConsoleProject> getJavaModules() {
        List<JavaConsoleProject> result = new ArrayList<>();
        if (rootProject.isJavaModule()) {
            result.add(rootProject);
        }
        List<JavaProject> subProjects = rootProject.getSubProjects();
        if (subProjects != null) {
            for (JavaProject subProject : subProjects) {
                JavaConsoleProject consoleProject = (JavaConsoleProject) subProject;
                if (consoleProject.isJavaModule()) {
                    result.add(consoleProject);
                }
            }
        }
        return result;
    }
}
