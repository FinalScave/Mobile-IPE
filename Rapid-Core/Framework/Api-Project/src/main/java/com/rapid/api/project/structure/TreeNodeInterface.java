package com.rapid.api.project.structure;

import com.rapid.util.function.Consumer;
import com.rapid.util.function.Predicate;

import java.util.List;

/**
 * 树形结构节点接口
 * @param <T> 节点数据类型
 */
public interface TreeNodeInterface<T> {
    /**
     * 是否为根节点
     */
    boolean isRoot();

    /**
     * 是否为叶子节点
     */
    boolean isLeaf();

    /**
     * 获取树的深度
     */
    int getDepth();

    /**
     * 判断树是否已展开
     */
    boolean isExpanded();

    /**
     * 设置树展开状态
     */
    void setExpanded(boolean expanded);

    /**
     * 获取节点数据
     * @return 节点数据
     */
    T getSource();

    /**
     * 设置节点数据
     * @param source 节点数据
     */
    void setSource(T source);

    /**
     * 获取当前节点的父节点
     * @return 父节点对象
     */
    TreeNodeInterface<T> getNodeParent();

    /**
     * 设置当前节点的父节点
     */
    void setParent(TreeNodeInterface<T> parent);

    /**
     * 获取所有子节点列表
     */
    List<? extends TreeNodeInterface<T>> getAllChildren();

    /**
     * 获取指定索引处的子节点
     * @param index 子节点索引
     */
    TreeNodeInterface<T> getChildAt(int index);

    /**
     * 添加一个子节点
     * @param childNode 子节点对象
     */
    void addChild(TreeNodeInterface<T> childNode);

    /**
     * 在指定索引处插入一个子节点
     * @param index 索引
     * @param childNode 子节点对象
     */
    void addChildAt(int index, TreeNodeInterface<T> childNode);

    /**
     * 展开当前节点
     */
    void expand();

    /**
     * 展开所有子节点
     */
    void expandAll();

    /**
     * 链式展开
     * @param prepareAction 展开前的准备工作
     * @param predicate 是否应该展开的条件表达式
     */
    void expandChain(Consumer<TreeNodeInterface<T>> prepareAction, Predicate<TreeNodeInterface<T>> predicate);

    /**
     * 向上展开
     */
    void expandUpward();

    /**
     * 折叠当前节点
     */
    void fold();

    /**
     * 折叠所有节点
     */
    void foldAll();

    /**
     * 移除指定的子节点
     * @param node 子节点对象
     */
    void removeChild(TreeNodeInterface<T> node);

    /**
     * 移除所有子节点
     */
    void removeAllChildren();

    /**
     * 删除当前节点
     */
    void delete();

    /**
     * 转换为线性列表
     */
    List<? extends TreeNodeInterface<T>> toList();

    /**
     * 向下进行访问
     */
    void accept(Visitor<T> visitor);

    /**
     * 向上进行访问
     */
    void acceptUpward(Visitor<T> visitor);

    interface Visitor<T> {
        void visitNode(TreeNodeInterface<T> node);
    }
}
