package com.rapid.api.framework.project.file;

import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.service.Service;
import com.rapid.internal.assembly.project.ProjectStructureServiceAssembler;

import java.util.List;

@AssembleBy(ProjectStructureServiceAssembler.class)
public interface ProjectStructureService extends Service {
    /**
     * 打开一个PSObject
     * @param psObject 欲打开的PSObject
     */
    void determineOpenPSObject(PSObject psObject);

    /**
     * 展开指定路径
     *
     * @param path 相对路径
     */
    void expandPath(String path);

    /**
     * 折叠指定路径
     *
     * @param path 相对路径
     */
    void foldPath(String path);

    /**
     * 通知工程结构管理器删除指定节点
     *
     * @param node 欲删除的节点
     */
    void notifyDelete(TreeNode<PSObject> node);

    /**
     * 通知工程结构管理器删除指定节点下的子文件
     *
     * @param node  父节点
     * @param child 欲删除节点
     */
    void notifyDeleteChild(TreeNode<PSObject> node, TreeNode<PSObject> child);

    /**
     * 通知工程结构管理器删除指定节点下的子文件
     *
     * @param node 文件树节点
     * @param object 欲删除工程结构对象
     */
    void notifyDeleteChild(TreeNode<PSObject> node, PSObject object);

    /**
     * 通知工程结构管理器增加指定节点下的子文件
     *
     * @param node 文件树节点
     * @param object 欲增加工程结构对象
     */
    void notifyAddChild(TreeNode<PSObject> node, PSObject object);

    /**
     * 通知刷新某个节点
     */
    void notifyRefreshNode(TreeNode<PSObject> node);

    /**
     * 通过路径取得节点
     * @param path 路径
     * @return 节点
     */
    TreeNode<PSObject> getNodeByPath(String path);

    /**
     * 更新根节点集
     * @param rootNodes 根节点集
     */
    void updateRootNodes(List<TreeNode<PSObject>> rootNodes);

    /**
     * 添加一个根节点
     * @param rootNode 根节点
     */
    void addRootNode(TreeNode<PSObject> rootNode);
}
