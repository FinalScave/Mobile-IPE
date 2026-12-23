package cn.tiecode.android.layout.page;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;

import com.qiplat.open.ui.module.image.QiImageView;
import com.qiplat.open.ui.module.text.QiTextView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tiecode.R;
import cn.tiecode.compiler.ide.TCViewClassInfo;


/**
 * 组件列表适配器
 * @author Scave
 */
public class ComponentAdapter extends BaseExpandableListAdapter {
    private final static String[] CATEGORIES = {"添加组件", "添加布局组件"};
    private final Context context;
    private final List<TCViewClassInfo> components;
    private final List<TCViewClassInfo> layouts;
    private final Map<String, Integer> simpleNameCount = new HashMap<>();

    public ComponentAdapter(Context context, List<TCViewClassInfo> components, List<TCViewClassInfo> layouts) {
        this.context = context;
        this.components = components;
        this.layouts = layouts;
        countSimpleNames(components);
        countSimpleNames(layouts);
    }

    @Override
    public int getGroupCount() {
        return CATEGORIES.length;
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        if (groupPosition == 0) {
            return components.size();
        } else if (groupPosition == 1) {
            return layouts.size();
        }
        return 0;
    }

    @Override
    public Object getGroup(int groupPosition) {
        return CATEGORIES[groupPosition];
    }

    @Override
    public Object getChild(int groupPosition, int childPosition) {
        if (groupPosition == 0) {
            return components.get(childPosition);
        } else if (groupPosition == 1) {
            return layouts.get(childPosition);
        }
        return null;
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
            convertView = LayoutInflater.from(context).inflate(R.layout.item_design_component_group, null);
            holder = new GroupViewHolder();
            holder.titleView = convertView.findViewById(R.id.component_group_item_title);
            convertView.setTag(holder);
        } else {
            holder = (GroupViewHolder) convertView.getTag();
        }
        holder.titleView.setText(CATEGORIES[groupPosition]);
        return convertView;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        ChildViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_design_component_child, null);
            holder = new ChildViewHolder();
            holder.iconView = convertView.findViewById(R.id.component_child_item_icon);
            holder.titleView = convertView.findViewById(R.id.component_child_item_title);
            convertView.setTag(holder);
        } else {
            holder = (ChildViewHolder) convertView.getTag();
        }
        if (groupPosition == 0) {
            holder.iconView.setImageResource(R.drawable.ic_layout_designer_element);
            holder.titleView.setText(getDisplayName(components.get(childPosition)));
        } else if (groupPosition == 1) {
            holder.iconView.setImageResource(R.drawable.ic_layout_designer_element2);
            holder.titleView.setText(getDisplayName(layouts.get(childPosition)));
        }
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

    private void countSimpleNames(List<TCViewClassInfo> classInfos) {
        for (TCViewClassInfo classInfo : classInfos) {
            String simpleName = getSimpleClassName(classInfo.name);
            Integer count = simpleNameCount.get(simpleName);
            simpleNameCount.put(simpleName, count == null ? 1 : count + 1);
        }
    }

    private String getDisplayName(TCViewClassInfo classInfo) {
        String simpleName = getSimpleClassName(classInfo.name);
        Integer count = simpleNameCount.get(simpleName);
        if (count != null && count > 1) {
            return classInfo.name;
        }
        return simpleName;
    }

    private String getSimpleClassName(String className) {
        if (className == null) {
            return "";
        }
        int index = className.lastIndexOf('.');
        if (index >= 0) {
            return className.substring(index + 1);
        }
        return className;
    }
}
