package com.qiplat.develop.framework.common.command.project;

import android.widget.Toast;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.command.Arguments;
import com.rapid.api.framework.common.command.Command;
import com.rapid.api.framework.project.ProjectActionKeys;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.preview.DefaultProjectPreview;
import com.rapid.boot.annotation.CommandRegistry;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;

public class ProjectCommands {
    @CommandRegistry(group = Command.GROUP_PROJECT, id = "project.open",
            displayName = "打开工程", displayNameEn = "Open Project")
    public static void openProject(Arguments args) {
        String path = args.getAndCast("path");
        if (path == null) {
            return;
        }
        try {
            DefaultProjectPreview projectPreview = new DefaultProjectPreview(new File(path));
            ProjectManager<?> projectManager = Platform.getProjectFramework().getManager(projectPreview.getTypeId());
            if (projectManager == null) {
                Toast.makeText(Platform.getActivity(), "未能打开工程: " + path, Toast.LENGTH_SHORT).show();
                return;
            }
            Project project = projectManager.newProject();
            project.setProjectDir(projectPreview.getProjectDir());
            Platform.getFramework().performAction2(ProjectActionKeys.OPEN_PROJECT, project, projectManager);
        } catch (IOException | JSONException ignore) {
        }
    }
}
