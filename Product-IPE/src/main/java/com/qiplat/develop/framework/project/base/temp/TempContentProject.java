package com.qiplat.develop.framework.project.base.temp;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.project.BaseProject;
import com.rapid.api.project.structure.PSStringContent;

import java.io.File;
import java.io.InputStream;

public class TempContentProject extends BaseProject {
    private final String name;
    public PSStringContent item;

    public TempContentProject(String name, String content) {
        this.name = name;
        setProjectDir(getTempProjectDir());
        this.item = new PSStringContent(name, content);
    }

    public TempContentProject(String name, String content, InputStream inputStream) {
        this.name = name;
        setProjectDir(getTempProjectDir());
        this.item = new PSStringContent(name, content, inputStream);
    }

    public PSStringContent getFileItem() {
        return item;
    }

    @Override
    public String getName() {
        return name;
    }

    private File getTempProjectDir() {
        String cachePath = Platform.getSystemPath().getPublicPath(PublicPath.CACHE) + "/tempProject";
        File file = new File(cachePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        return file;
    }
}
