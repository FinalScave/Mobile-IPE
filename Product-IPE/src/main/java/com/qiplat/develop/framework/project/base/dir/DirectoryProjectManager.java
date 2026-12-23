package com.qiplat.develop.framework.project.base.dir;

import android.app.Activity;
import android.graphics.drawable.Drawable;

import com.qiplat.develop.R;
import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.project.Project;
import com.rapid.api.project.TypeDescription;
import com.rapid.api.project.CodeProjectManager;
import com.rapid.api.project.preview.DefaultProjectPreview;
import com.rapid.api.project.preview.ProjectPreview;
import com.rapid.framework.Rapid;
import com.rapid.util.android.ContextUtils;
import com.rapid.util.file.FileUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

public class DirectoryProjectManager extends CodeProjectManager<DirectoryProject> {
    public final static String TYPE = "文件夹工程";
    public final static String TYPE_ID = "dir";

    private DirectoryProjectManager() {
        this.fileManager = new DirectoryProjectFileManager();
    }

    private static class Holder {
        final static DirectoryProjectManager INSTANCE = new DirectoryProjectManager();
    }

    public static DirectoryProjectManager getInstance() {
        return Holder.INSTANCE;
    }

    @Override
    public String getIdentifier() {
        return TYPE_ID;
    }

    @Override
    public TypeDescription getTypeDescription() {
        Activity activity = Rapid.getInstance().getData(CommonDataKeys.ACTIVITY);
        Drawable drawable = ContextUtils.getDrawable(activity, R.drawable.ic_directory);
        return new TypeDescription(TYPE, TypeDescription.CONSOLE, drawable);
    }

    @Override
    public DirectoryProject newProject() {
        return new DirectoryProject();
    }

    @Override
    public boolean isProjectDir(File dir) {
        return false;
    }

    public ProjectPreview createTarget(File dir) throws JSONException, IOException {
        File projectDir;
        try {
            String projectPath = Platform.getSystemPath().getPublicPath(PublicPath.PROJECTS);
            projectDir = new File(projectPath, dir.getName());
            projectDir.mkdir();
            File jsonFile = new File(projectDir, Project.FILE_PROPERTY);
            JSONObject object = new JSONObject();
            object.put(Project.NAME, dir.getPath());
            TypeDescription typeDescription = getTypeDescription();
            object.put(Project.KIND, typeDescription.getConfirmation());
            object.put(Project.TYPE, typeDescription.getName());
            object.put(Project.TYPE_ID, getIdentifier());
            object.put(DirectoryProject.KEY_REF_PATH, dir.getPath());
            String content = object.toString(4);
            FileUtils.writeFile(content, jsonFile);
        } catch (Exception e) {
            projectDir = dir;
        }
        return new DefaultProjectPreview(projectDir);
    }
}
