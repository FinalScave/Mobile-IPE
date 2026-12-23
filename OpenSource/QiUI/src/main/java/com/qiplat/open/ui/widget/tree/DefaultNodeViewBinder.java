package com.qiplat.open.ui.widget.tree;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

import com.qiplat.open.ui.R;

public class DefaultNodeViewBinder<T> implements NodeViewBinder<T> {
    private Drawable arrowRightDrawable;
    private Drawable arrowDownDrawable;

    public DefaultNodeViewBinder(Context context) {
        this.arrowRightDrawable = ContextCompat.getDrawable(context, R.drawable.ic_arrow_right);
        this.arrowDownDrawable = ContextCompat.getDrawable(context, R.drawable.ic_arrow_down);
    }

    @Override
    public View onBindView(Context context, TreeNode<T> node, View convertView) {
        ViewHolder holder;
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = View.inflate(context, R.layout.item_tree_view_default, null);
            holder.nodeIconView = convertView.findViewById(R.id.tree_icon);
            holder.nodeTextView = convertView.findViewById(R.id.tree_text);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        onBindViewHolder(node, holder);
        return convertView;
    }

    public void onBindViewHolder(TreeNode<T> node, ViewHolder holder) {
        holder.nodeTextView.setText((CharSequence) node.getSource());
        if (node.isExpanded()) {
            holder.nodeIconView.setImageDrawable(arrowDownDrawable);
        } else {
            holder.nodeIconView.setImageDrawable(arrowRightDrawable);
        }
    }

    public static class ViewHolder {
        public AppCompatImageView nodeIconView;
        public AppCompatTextView nodeTextView;
    }
}
