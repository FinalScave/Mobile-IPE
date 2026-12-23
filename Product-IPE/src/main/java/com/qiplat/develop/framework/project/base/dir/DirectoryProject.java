package com.qiplat.develop.framework.project.base.dir;

import com.rapid.api.project.BaseProject;
import com.rapid.api.project.Project;
import com.rapid.util.file.FileUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

/**
 * 文件夹工程
 */
public class DirectoryProject extends BaseProject {
    public final static String KEY_REF_PATH = "refPath";

    private File referenceDir;

    @Override
    public void prepare() {
        try {
            String text = FileUtils.readFile(getChildFile(Project.FILE_PROPERTY));
            JSONObject object = new JSONObject(text);
            String refPath = object.getString(KEY_REF_PATH);
            this.referenceDir = new File(refPath);
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }

    public File getReferenceDir() {
        return referenceDir;
    }
}
