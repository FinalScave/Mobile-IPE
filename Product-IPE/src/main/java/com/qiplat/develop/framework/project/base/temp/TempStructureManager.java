package com.qiplat.develop.framework.project.base.temp;

import com.rapid.api.project.BaseProjectFileManager;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;

import java.util.Collections;
import java.util.List;

public class TempStructureManager extends BaseProjectFileManager<TempContentProject> {

    @Override
    public List<TreeNode<PSObject>> getStructureRoots(TempContentProject project) {
        return Collections.singletonList(new TreeNode<>(project.getFileItem()));
    }
}
