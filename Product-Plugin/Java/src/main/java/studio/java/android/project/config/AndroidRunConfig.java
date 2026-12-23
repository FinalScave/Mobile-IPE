package studio.java.android.project.config;

import com.rapid.api.project.component.running.TaskRunConfiguration;

import studio.java.android.project.AndroidProject;
import studio.java.api.project.JavaProject;

import java.util.ArrayList;
import java.util.List;

public abstract class AndroidRunConfig extends TaskRunConfiguration {
    protected AndroidProject rootProject;

    public AndroidRunConfig(AndroidProject rootProject) {
        this.rootProject = rootProject;
    }

    public AndroidProject getRootProject() {
        return rootProject;
    }

    public List<AndroidProject> getAppModules() {
        List<AndroidProject> result = new ArrayList<>();
        if (rootProject.isAppModule()) {
            result.add(rootProject);
        }
        List<JavaProject> subProjects = rootProject.getSubProjects();
        if (subProjects != null) {
            for (JavaProject subProject : subProjects) {
                AndroidProject androidProject = (AndroidProject) subProject;
                if (androidProject.isAppModule()) {
                    result.add(androidProject);
                }
            }
        }
        return result;
    }
}
