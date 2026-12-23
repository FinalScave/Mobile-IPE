package com.qiplat.open.ui.widget.tree.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.qiplat.open.ui.widget.tree.DefaultNodeViewBinder;
import com.qiplat.open.ui.widget.tree.NodeViewBinder;
import com.qiplat.open.ui.util.DensityUtils;
import com.qiplat.open.ui.widget.tree.TreeNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TreeViewAdapter<T> extends BaseAdapter {

    private int paddingSpace;
    private NodeViewBinder<T> binder;
    private final Context context;
    private List<TreeNode<T>> rootNodes;
    private final List<TreeNode<T>> allNodes = new ArrayList<>();

    public TreeViewAdapter(Context context, TreeNode<T> rootNode) {
        this(context, rootNode, null);
    }

    public TreeViewAdapter(Context context, List<TreeNode<T>> rootNodes) {
        this(context, rootNodes, null);
    }

    public TreeViewAdapter(Context context, TreeNode<T> rootNode, NodeViewBinder<T> binder) {
        this(context, Collections.singletonList(rootNode), binder);
    }

    public TreeViewAdapter(Context context, List<TreeNode<T>> rootNodes, NodeViewBinder<T> binder) {
        this.context = context;
        this.rootNodes = rootNodes;
        this.binder = binder;
        if (this.binder == null) {
            this.binder = new DefaultNodeViewBinder<>(context);
        }
        for (TreeNode<T> datum : this.rootNodes) {
            allNodes.addAll(datum.toLinearList());
        }

        this.paddingSpace = DensityUtils.dipToPx(context, 5);
    }

    @Override
    public int getCount() {
        return allNodes.size();
    }

    @Override
    public TreeNode<T> getItem(int position) {
        return allNodes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        TreeNode<T> node = allNodes.get(position);
        convertView = binder.onBindView(context, node, convertView);
        convertView.setPadding(getPaddingLeft(node), convertView.getPaddingTop(),
                convertView.getPaddingRight(), convertView.getPaddingBottom());
        return convertView;
    }

    @Override
    public void notifyDataSetChanged() {
        allNodes.clear();
        for (TreeNode<T> datum : rootNodes) {
            allNodes.addAll(datum.toLinearList());
        }
        super.notifyDataSetChanged();
    }

    public void setPaddingSpace(int paddingSpace) {
        this.paddingSpace = paddingSpace;
    }

    public void setViewBinder(NodeViewBinder<T> binder) {
        this.binder = binder;
    }

    /**
     * 设置根节点
     * @param TreeNode 根节点对象
     */
    public void setRootNode(TreeNode<T> TreeNode) {
        this.rootNodes.clear();
        this.rootNodes.add(TreeNode);
        notifyDataSetChanged();
    }

    /**
     * 设置根节点
     * @param TreeNodes 根节点对象集合
     */
    public void setRootNodes(List<TreeNode<T>> TreeNodes) {
        this.rootNodes = TreeNodes;
        notifyDataSetChanged();
    }

    public void addRootNode(TreeNode<T> rootTreeNode) {
        this.rootNodes.add(rootTreeNode);
        notifyDataSetChanged();
    }

    public void removeRootNode(TreeNode<T> rootTreeNode) {
        this.rootNodes.remove(rootTreeNode);
        notifyDataSetChanged();
    }

    private int getPaddingLeft(TreeNode<T> TreeNode) {
        return DensityUtils.dipToPx(context, paddingSpace * TreeNode.getDepth());
    }
}