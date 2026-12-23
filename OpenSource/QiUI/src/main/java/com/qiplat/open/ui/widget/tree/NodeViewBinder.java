package com.qiplat.open.ui.widget.tree;

import android.content.Context;
import android.view.View;

public interface NodeViewBinder<T> {

    /**
     * 绑定树形列表框表项布局
     * @param node 树节点
     * @param convertView View
     */
    View onBindView(Context context, TreeNode<T> node, View convertView);
}
