package com.rapid.api.component.widget.tree;

import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;

import java.util.List;

/**
 * 工程结构视图接口
 */
public interface PSObjectTreeView {
    /**
     * 是否开启链式展开功能
     * @param enabled 如果开启，传入true，否则false
     */
    void setChainExpandingEnabled(boolean enabled);

    /**
     * 展开指定路径
     * @param path 路径
     */
    void expandPath(String path);

    /**
     * 折叠指定路径
     * @param path 路径
     */
    void foldPath(String path);

    /**
     * 通知删除指定节点
     * @param node 节点
     */
    void notifyDelete(TreeNode<PSObject> node);

    /**
     * 通知指定子节点删除某文件
     *
     * @param parent 节点
     * @param object 节点对象
     */
    void notifyDeleteChild(TreeNode<PSObject> parent, PSObject object);

    /**
     * 通知子节点已删除指定子节点
     *
     * @param parent 节点
     * @param child  已删除子节点
     */
    void notifyDeleteChild(TreeNode<PSObject> parent, TreeNode<PSObject> child);

    /**
     * 通知指定节点增加文件
     *
     * @param parent 节点
     * @param object 增加的工程结构对象
     */
    void notifyAddChild(TreeNode<PSObject> parent, PSObject object);

    /**
     * 通知指定节点增加子节点
     *
     * @param parent 节点
     * @param child  欲增加子节点
     */
    void notifyAddChild(TreeNode<PSObject> parent, TreeNode<PSObject> child);

    /**
     * 通过路径获得节点
     *
     * @param path 子目录,如"app/src/main/java"
     */
    TreeNode<PSObject> findNodeByPath(String path);

    /**
     * 强制刷新指定文件节点下的子节点
     *
     * @param node 欲刷新的文件节点
     */
    void forceRefresh(TreeNode<PSObject> node);

    /**
     * 更新根节点集
     *
     * @param rootNodes 新的File对象
     */
    void updateRootNodes(List<TreeNode<PSObject>> rootNodes);

    /**
     * 增加根节点
     *
     * @param rootNode 新的File对象
     */
    void addRootNode(TreeNode<PSObject> rootNode);

    /**
     * 更新数据
     */
    void updateData();

    /**
     * 获取结构状态数据
     */
    StructureStates getStructureStates();
}
