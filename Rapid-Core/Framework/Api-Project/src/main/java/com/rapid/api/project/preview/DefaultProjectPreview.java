package com.rapid.api.project.preview;

import com.rapid.api.project.Project;
import com.rapid.api.project.TypeDescription;
import com.rapid.api.project.internal.unknown.UnknownProjectManager;
import com.rapid.util.file.FileUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

/**
 * 临时工程类，用于加载未知工程基础信息
 *
 * @author Scave
 */
public class DefaultProjectPreview implements ProjectPreview {
    private File projectDir;
    private String type = "未知工程类型";
    private String typeId = "未知工程类型ID";
    private String name = "未知名称";
    private int kind = 0;

    public DefaultProjectPreview(File projectDir) throws IOException, JSONException {
        initProject(projectDir);
    }

    public void initProject(File projectDir) throws IOException, JSONException {
        this.projectDir = projectDir;
        File propertyFile = new File(projectDir, Project.FILE_PROPERTY);
        if (!propertyFile.exists()) {
            this.name = projectDir.getName();
            this.kind = TypeDescription.CONSOLE;
            this.type = UnknownProjectManager.TYPE;
            this.typeId = UnknownProjectManager.TYPE_ID;
            return;
        }
        String text = FileUtils.readFile(propertyFile);
        JSONObject object = new JSONObject(text);
        if (object.has("project_name")) {
            this.name = object.getString("project_name");
        } else {
            this.name = object.optString(Project.NAME, projectDir.getName());
        }
        if (object.has("classification")) {
            this.type = object.getString("classification");
        } else {
            this.type = object.optString(Project.TYPE, "unknown");
        }
        if (object.has("classification_id")) {
            this.typeId = object.getString("classification_id");
        } else {
            this.typeId = object.optString(Project.TYPE_ID, "unknown");
        }
        if (object.has("project_kind")) {
            this.kind = object.getInt("project_kind");
        } else {
            this.kind = object.optInt(Project.KIND, 0);
        }
    }

    public File getProjectDir() {
        return projectDir;
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public String getTypeId() {
        return typeId;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getKind() {
        return kind;
    }

    @Override
    public long lastModified() {
        return projectDir.lastModified();
    }
}
