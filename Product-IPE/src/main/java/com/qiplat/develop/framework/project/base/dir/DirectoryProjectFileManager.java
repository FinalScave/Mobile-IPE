package com.qiplat.develop.framework.project.base.dir;

import com.rapid.api.project.Project;
import com.rapid.api.project.DefaultProjectFileManager;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.PSFile;
import com.rapid.api.project.structure.TreeNode;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DirectoryProjectFileManager extends DefaultProjectFileManager {
    @Override
    public List<TreeNode<PSObject>> getStructureRoots(Project project) {
        DirectoryProject directoryProject = (DirectoryProject) project;
        File referenceDir = directoryProject.getReferenceDir();
        if (!referenceDir.exists()) {
            return null;
        }
        PSFile file = new PSFile(referenceDir);
        TreeNode<PSObject> node = new TreeNode<>(file);
        List<TreeNode<PSObject>> roots = new ArrayList<>();
        roots.add(node);
        return roots;
    }
}
