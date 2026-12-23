package com.rapid.android.ui.widget.designer.right;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;

import com.rapid.android.ui.R;
import com.qiplat.open.ui.module.image.QiImageView;
import com.qiplat.open.ui.module.text.QiTextView;
import com.rapid.api.component.designer.property.Property;
import com.rapid.api.component.designer.property.PropertyGroup;

import java.util.List;

public class PropertyItemAdapter extends BaseExpandableListAdapter {
    private final Context context;
    private List<PropertyGroup> propertyGroups;

    public PropertyItemAdapter(Context context) {
        this.context = context;
    }

    public void setPropertyItemGroups(List<PropertyGroup> propertyGroups) {
        this.propertyGroups = propertyGroups;
        notifyDataSetChanged();
    }

    @Override
    public int getGroupCount() {
        if (propertyGroups == null) {
            return 0;
        }
        return propertyGroups.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        if (propertyGroups == null) {
            return 0;
        }
        return propertyGroups.get(groupPosition).count();
    }

    @Override
    public PropertyGroup getGroup(int groupPosition) {
        if (propertyGroups == null) {
            return null;
        }
        return propertyGroups.get(groupPosition);
    }

    @Override
    public Property getChild(int groupPosition, int childPosition) {
        if (propertyGroups == null) {
            return null;
        }
        return getGroup(groupPosition).at(childPosition);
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
            convertView = LayoutInflater.from(context).inflate(R.layout.item_designer_property_group, null);
            holder = new GroupViewHolder();
            holder.titleView = convertView.findViewById(R.id.property_item_title);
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
            convertView = LayoutInflater.from(context).inflate(R.layout.item_designer_property_child, null);
            holder = new ChildViewHolder();
            holder.iconView = convertView.findViewById(R.id.element_property_item_icon);
            holder.titleView = convertView.findViewById(R.id.element_property_item_title);
            convertView.setTag(holder);
        } else {
            holder = (ChildViewHolder) convertView.getTag();
        }
        Property item = getChild(groupPosition, childPosition);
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
