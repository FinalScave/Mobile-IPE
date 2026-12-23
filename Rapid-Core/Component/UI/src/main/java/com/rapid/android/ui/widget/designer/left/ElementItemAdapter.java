package com.rapid.android.ui.widget.designer.left;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;

import com.rapid.android.ui.R;
import com.qiplat.open.ui.module.image.QiImageView;
import com.qiplat.open.ui.module.text.QiTextView;
import com.rapid.api.component.designer.element.ElementClass;
import com.rapid.api.component.designer.element.ElementClassGroup;

import java.util.List;

public class ElementItemAdapter extends BaseExpandableListAdapter {
    private final Context context;
    private List<ElementClassGroup> elementClassGroups;

    public ElementItemAdapter(Context context) {
        this.context = context;
    }

    public void setElementItemGroups(List<ElementClassGroup> groups) {
        this.elementClassGroups = groups;
        notifyDataSetChanged();
    }

    @Override
    public int getGroupCount() {
        if (elementClassGroups == null) {
            return 0;
        }
        return elementClassGroups.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        if (elementClassGroups == null) {
            return 0;
        }
        return elementClassGroups.get(groupPosition).count();
    }

    @Override
    public ElementClassGroup getGroup(int groupPosition) {
        if (elementClassGroups == null) {
            return null;
        }
        return elementClassGroups.get(groupPosition);
    }

    @Override
    public ElementClass getChild(int groupPosition, int childPosition) {
        if (elementClassGroups == null) {
            return null;
        }
        return elementClassGroups.get(groupPosition).at(childPosition);
    }

    @Override
    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @Override
    public boolean hasStableIds() {
        return true;
    }

    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        GroupViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_designer_element_group, null);
            holder = new GroupViewHolder();
            holder.titleView = convertView.findViewById(R.id.element_group_item_title);
            convertView.setTag(holder);
        } else {
            holder = (GroupViewHolder) convertView.getTag();
        }
        holder.titleView.setText(getGroup(groupPosition).getCategory());
        return convertView;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        ChildViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_designer_element_child, null);
            holder = new ChildViewHolder();
            holder.iconView = convertView.findViewById(R.id.element_child_item_icon);
            holder.titleView = convertView.findViewById(R.id.element_child_item_title);
            convertView.setTag(holder);
        } else {
            holder = (ChildViewHolder) convertView.getTag();
        }
        ElementClass item = getChild(groupPosition, childPosition);
        holder.iconView.setImageDrawable(item.getIcon());
        holder.titleView.setText(item.getName());
        return convertView;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }

    static class GroupViewHolder {
        QiTextView titleView;
    }

    static class ChildViewHolder {
        QiImageView iconView;
        QiTextView titleView;
    }
}
