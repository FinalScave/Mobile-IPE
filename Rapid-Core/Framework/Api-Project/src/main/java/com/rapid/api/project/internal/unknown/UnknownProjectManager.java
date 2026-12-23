package com.rapid.api.project.internal.unknown;

import com.rapid.api.project.BaseProjectManager;
import com.rapid.api.project.TypeDescription;

import java.io.File;

public class UnknownProjectManager extends BaseProjectManager<UnknownProject> {

    public final static String TYPE = "未知工程";
    public final static String TYPE_ID = "unknown";
    private static UnknownProjectManager INSTANCE;

    private UnknownProjectManager() {
    }

    public static UnknownProjectManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new UnknownProjectManager();
        }
        return INSTANCE;
    }

    @Override
    public String getIdentifier() {
        return TYPE_ID;
    }

    @Override
    public TypeDescription getTypeDescription() {
        return new TypeDescription(TYPE, TypeDescription.APPLICATION, null);
    }

    @Override
    public UnknownProject newProject() {
        return new UnknownProject();
    }

    @Override
    public boolean isProjectDir(File dir) {
        return false;
    }
}
