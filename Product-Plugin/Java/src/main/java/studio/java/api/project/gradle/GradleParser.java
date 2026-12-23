package studio.java.api.project.gradle;

import java.io.File;

public interface GradleParser {
    void parse(File gradleFile) throws Exception;
}
