package studio.java.base.project.gradle;

import java.io.File;

public interface GradleProcessor {
    void process(File gradleFile) throws Exception;
}
