package com.rapid.api.framework.project.file;

import com.rapid.api.component.widget.tree.TreeItemViewHolder;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;
import com.rapid.framework.event.Event;

public interface ProjectFileUiEvent extends Event {
    /**
     * 绑定项目视图
     * @param holder 树形框ViewHolder
     * @param node 当前节点对象
     */
    void onBindView(TreeItemViewHolder holder, TreeNode<PSObject> node);
}
