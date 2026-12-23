package com.qiplat.develop.page.module.setting.editor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import com.qiplat.develop.R;
import com.rapid.api.component.widget.editor.ColorConfigGroup;
import com.rapid.api.component.widget.editor.ColorConfig;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.util.Pair;

import java.util.ArrayList;
import java.util.List;

public class EditorColorConfigAdapter extends BaseExpandableListAdapter {
    private final Context context;
    private final EditorTheme editorTheme;
    private final List<ColorConfigGroup> colorConfigGroups;

    public EditorColorConfigAdapter(Context context, EditorTheme editorTheme) {
        this.context = context;
        this.editorTheme = editorTheme;
        // 无论是不是新建主题都要将配置拷贝一遍，保存时再应用，不能直接在原数据上修改
        this.colorConfigGroups = new ArrayList<>();
        for (ColorConfigGroup group : editorTheme.getColorConfigs()) {
            colorConfigGroups.add(group.copy());
        }
    }

    public List<? extends ColorConfigGroup> getModifiedConfigs() {
        return colorConfigGroups;
    }

    @Override
    public int getGroupCount() {
        return colorConfigGroups.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return colorConfigGroups.get(groupPosition).getConfigItems().size();
    }

    @Override
    public ColorConfigGroup getGroup(int groupPosition) {
        return colorConfigGroups.get(groupPosition);
    }

    @Override
    public ColorConfig getChild(int groupPosition, int childPosition) {
        return getGroup(groupPosition).getConfigItems().get(childPosition);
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
            holder = new GroupViewHolder();
            convertView = LayoutInflater.from(context).inflate(R.layout.item_editor_config_group, parent, false);
            convertView.setTag(holder);
            holder.arrowView = convertView.findViewById(R.id.editor_config_group_arrow);
            holder.titleView = convertView.findViewById(R.id.editor_config_group_title);
        } else {
            holder = (GroupViewHolder) convertView.getTag();
        }
        if (isExpanded) {
            holder.arrowView.setImageResource(R.drawable.ic_arrow_down);
        } else {
            holder.arrowView.setImageResource(R.drawable.ic_arrow_right);
        }
        holder.titleView.setText(getGroup(groupPosition).getName());
        return convertView;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        ChildViewHolder holder;
        if (convertView == null) {
            holder = new ChildViewHolder();
            convertView = LayoutInflater.from(context).inflate(R.layout.item_editor_config_child, parent, false);
            convertView.setTag(holder);
            holder.nameView = convertView.findViewById(R.id.editor_config_color_name);
            holder.descView = convertView.findViewById(R.id.editor_config_color_desc);
            holder.drawableView = convertView.findViewById(R.id.editor_config_color_drawable);
        } else {
            holder = (ChildViewHolder) convertView.getTag();
        }
        ColorConfigGroup group = getGroup(groupPosition);
        ColorConfig colorConfig = group.getConfigItems().get(childPosition);
        holder.nameView.setText(colorConfig.name);
        int color = colorConfig.color;
        if (color == 0 && colorConfig.parentKey != null) {
            Pair<ColorConfigGroup, ColorConfig> pair = editorTheme.findParentColor(group.getParentId(), colorConfig.parentKey);
            if (pair != null && pair.value != null) {
                color = pair.value.color;
                holder.descView.setVisibility(View.VISIBLE);
                holder.descView.setText(context.getString(R.string.text_theme_color_extends,
                        pair.key.getName(), pair.value.name));
            } else {
                holder.descView.setVisibility(View.GONE);
            }
        } else {
            holder.descView.setVisibility(View.GONE);
        }
        holder.drawableView.setBackgroundColor(color);
        return convertView;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }

    static class GroupViewHolder {
        AppCompatImageView arrowView;
        AppCompatTextView titleView;
    }

    static class ChildViewHolder {
        AppCompatTextView nameView;
        AppCompatTextView descView;
        View drawableView;
    }
}
