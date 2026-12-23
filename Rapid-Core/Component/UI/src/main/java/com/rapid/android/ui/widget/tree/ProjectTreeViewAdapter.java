package com.rapid.android.ui.widget.tree;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.rapid.android.ui.R;
import com.qiplat.open.ui.util.DensityUtils;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.graphics.icon.Icon;
import com.rapid.api.project.structure.PSExpandableObject;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;
import com.rapid.framework.Rapid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProjectTreeViewAdapter extends BaseAdapter {
    private int paddingSpace;
    private final Context context;
    private List<TreeNode<PSObject>> rootNodes;
    private final List<TreeNode<PSObject>> allNodes = new ArrayList<>();
    private OnNodeBindListener listener;

    public ProjectTreeViewAdapter(Context context, TreeNode<PSObject> rootNode) {
        this(context, Collections.singletonList(rootNode));
    }

    public ProjectTreeViewAdapter(Context context, List<TreeNode<PSObject>> rootNodes) {
        this.context = context;
        this.rootNodes = rootNodes;
        for (TreeNode<PSObject> datum : this.rootNodes) {
            allNodes.addAll(datum.toLinearList());
        }

        this.paddingSpace = DensityUtils.dipToPx(context, 5);
    }

    @Override
    public int getCount() {
        return allNodes.size();
    }

    @Override
    public TreeNode<PSObject> getItem(int position) {
        return allNodes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        TreeNode<PSObject> node = allNodes.get(position);
        ProjectTreeViewHolder holder;
        if (convertView == null) {
            holder = new ProjectTreeViewHolder();
            convertView = View.inflate(context, R.layout.item_tree_view_file, null);
            holder.stateIconView = convertView.findViewById(R.id.binder_file_state);
            holder.fileIconView = convertView.findViewById(R.id.binder_file_icon);
            holder.fileNameView = convertView.findViewById(R.id.binder_file_name);
            convertView.setTag(holder);
        } else {
            holder = (ProjectTreeViewHolder) convertView.getTag();
        }
        IconService provider = Rapid.getInstance().getService(CommonServiceKeys.ICON);
        if (node.isExpanded()) {
            Icon icon = provider.getIcon(IconService.NODE_ARROW_DOWN);
            holder.stateIconView.setImageIcon(icon);
        } else {
            Icon icon = provider.getIcon(IconService.NODE_ARROW_RIGHT);
            holder.stateIconView.setImageIcon(icon);
        }
        PSObject object = node.getSource();
        String name = object.getName();
        holder.fileNameView.setText(name);

        //加载图标
        Drawable icon = object.getIcon();
        if (icon == null) {
            if (object.isDirectory()) {
                icon = provider.getIcon(IconService.DIRECTORY).getDrawable();
            } else {
                String suffix = object.getExtension();
                icon = provider.getFileIcon(suffix).getDrawable();
            }
        }
        holder.fileIconView.setImageDrawable(icon);
        holder.hideStateView();
        if (object.isDirectory() ||
                (object instanceof PSExpandableObject
                        && ((PSExpandableObject) object).hasExtraExpansionCase())) {
            holder.showStateView();
        }

        //事件通知
        if (this.listener != null) {
            listener.onBind(holder, node);
        }
        convertView.setPadding(getPaddingLeft(node), convertView.getPaddingTop(),
                convertView.getPaddingRight(), convertView.getPaddingBottom());
        return convertView;
    }

    @Override
    public void notifyDataSetChanged() {
        allNodes.clear();
        for (TreeNode<PSObject> datum : rootNodes) {
            allNodes.addAll(datum.toLinearList());
        }
        super.notifyDataSetChanged();
    }

    public void setPaddingSpace(int paddingSpace) {
        this.paddingSpace = paddingSpace;
    }

    public void setRootNode(TreeNode<PSObject> TreeNode) {
        this.rootNodes.clear();
        this.rootNodes.add(TreeNode);
        notifyDataSetChanged();
    }

    public void setRootNodes(List<TreeNode<PSObject>> TreeNodes) {
        this.rootNodes = TreeNodes;
        notifyDataSetChanged();
    }

    public void addRootNode(TreeNode<PSObject> rootTreeNode) {
        this.rootNodes.add(rootTreeNode);
        notifyDataSetChanged();
    }

    public void removeRootNode(TreeNode<PSObject> rootTreeNode) {
        this.rootNodes.remove(rootTreeNode);
        notifyDataSetChanged();
    }

    private int getPaddingLeft(TreeNode<PSObject> TreeNode) {
        return DensityUtils.dipToPx(context, paddingSpace * TreeNode.getDepth());
    }

    public void setOnNodeBindListener(OnNodeBindListener listener) {
        this.listener = listener;
    }

    public interface OnNodeBindListener {
        void onBind(ProjectTreeViewHolder holder, TreeNode<PSObject> node);
    }
}