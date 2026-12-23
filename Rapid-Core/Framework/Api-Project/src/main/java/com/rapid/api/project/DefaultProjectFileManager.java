package com.rapid.api.project;

import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.PSFile;
import com.rapid.api.project.structure.TreeNode;

import java.util.ArrayList;
import java.util.List;

/**
 * 基础本地项目文件管理器
 */
public class DefaultProjectFileManager<T extends Project> extends BaseProjectFileManager<T> {

    @Override
    public List<TreeNode<PSObject>> getStructureRoots(T project) {
        PSFile file = new PSFile(project.getProjectDir());
        TreeNode<PSObject> node = new TreeNode<>(file);
        List<TreeNode<PSObject>> roots = new ArrayList<>();
        roots.add(node);
        return roots;
    }
}
