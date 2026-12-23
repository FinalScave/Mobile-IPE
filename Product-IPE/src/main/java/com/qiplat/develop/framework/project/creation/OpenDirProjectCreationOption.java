package com.qiplat.develop.framework.project.creation;

import android.widget.Toast;

import com.qiplat.develop.R;
import com.qiplat.develop.framework.ExtObject;
import com.qiplat.develop.framework.project.base.dir.DirectoryProjectManager;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.api.framework.project.primary.ProjectCreationOption;
import com.rapid.api.project.preview.MigrateException;
import com.rapid.api.project.preview.ProjectPreview;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;

public class OpenDirProjectCreationOption extends ExtObject implements ProjectCreationOption {

    @Override
    public String getName() {
        return getString(R.string.option_create_project_open_folder);
    }

    @Override
    public void gotoCreateProject() {
        openFileSelector(null, IntentKeys.FILE_SELECTION_MODE_DIR_ONLY, path -> {
            if (path == null) {
                return;
            }
            importDir(path);
        });
    }

    private void importDir(String path) {
        File dir = new File(path);
        try {
            ProjectPreview migratedProject = tryMigrateProject(dir);
            getProjectFramework().addProjectPreview(migratedProject);
        } catch (JSONException | IOException e) {
            // ignore
        }
    }

    private ProjectPreview tryMigrateProject(File dir) throws JSONException, IOException {
        try {
            File destDir = new File(
                    getSystemPath().getPublicPath(PublicPath.PROJECTS), dir.getName());
            ProjectPreview migrated = getProjectFramework().migrateProject(dir, destDir);
            Toast.makeText(
                    getActivity(),
                    getString(R.string.tip_project_identify_success, migrated.getType()),
                    Toast.LENGTH_SHORT
            ).show();
            return migrated;
        } catch (MigrateException e) {
            DirectoryProjectManager dirManager = DirectoryProjectManager.getInstance();
            return dirManager.createTarget(dir);
        }
    }
}
