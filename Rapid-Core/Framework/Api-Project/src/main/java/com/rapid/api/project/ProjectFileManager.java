package com.rapid.api.project;

import com.rapid.api.project.event.ProjectFileEvent;
import com.rapid.api.project.structure.FileExtender;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;

import java.util.List;

/**
 * 工程文件管理器
 */
public interface ProjectFileManager<T extends Project>
        extends FileExtender, ProjectFileEvent {

    /**
     * 获取工程结构的根，用于加载工程结构
     */
    List<TreeNode<PSObject>> getStructureRoots(T project);
}
