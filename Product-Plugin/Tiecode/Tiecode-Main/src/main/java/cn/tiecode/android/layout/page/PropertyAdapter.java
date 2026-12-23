package cn.tiecode.android.layout.page;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;

import com.qiplat.open.ui.module.text.QiTextView;

import java.util.List;

import cn.tiecode.R;
import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYEntity;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

public class PropertyAdapter extends BaseExpandableListAdapter {
    private final static String[] CATEGORIES = {"基础属性", "扩展属性", "布局属性", "其它属性"};
    private final Context context;
    private final List<TCViewEditableProperty> baseProperties;
    private final List<TCViewEditableProperty> extraProperties;
    private final List<TCViewEditableProperty> layoutProperties;
    private TLYEntity entity;

    public PropertyAdapter(Context context,
                           List<TCViewEditableProperty> baseProperties,
                           List<TCViewEditableProperty> extraProperties,
                           List<TCViewEditableProperty> layoutProperties) {
        this.context = context;
        this.baseProperties = baseProperties;
        this.extraProperties = extraProperties;
        this.layoutProperties = layoutProperties;
    }

    public void setEntity(TLYEntity entity) {
        this.entity = entity;
    }

    @Override
    public int getGroupCount() {
        return CATEGORIES.length;
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        if (entity == null) {
            return 0;
        }
        if (groupPosition == 0) {
            return baseProperties.size();
        } else if (groupPosition == 1) {
            return extraProperties.size();
        } else if (groupPosition == 2) {
            return layoutProperties.size();
        } else if (groupPosition == 3) {
            return entity == null ? 0 : 1;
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
            return baseProperties.get(childPosition);
        } else if (groupPosition == 1) {
            return extraProperties.get(childPosition);
        } else if (groupPosition == 2) {
            return layoutProperties.get(childPosition);
        } else if (groupPosition == 3) {
            return "名称";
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
            convertView = LayoutInflater.from(context).inflate(R.layout.item_design_property_group, null);
            holder = new GroupViewHolder();
            holder.titleView = convertView.findViewById(R.id.property_item_title);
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
            convertView = LayoutInflater.from(context).inflate(R.layout.item_design_property_child, null);
            holder = new ChildViewHolder();
            holder.titleView = convertView.findViewById(R.id.property_child_item_title);
            convertView.setTag(holder);
        } else {
            holder = (ChildViewHolder) convertView.getTag();
        }
        if (groupPosition == 0) {
            holder.titleView.setText(genItem(baseProperties.get(childPosition)));
        } else if (groupPosition == 1) {
            holder.titleView.setText(genItem(extraProperties.get(childPosition)));
        } else if (groupPosition == 2) {
            holder.titleView.setText(genItem(layoutProperties.get(childPosition)));
        } else if (groupPosition == 3) {
            if (childPosition == 0) {
                String name = "名称";
                String entityName = TLYOperator.getEntityName(entity);
                if (entityName != null) {
                    name += " = " + entityName;
                }
                holder.titleView.setText(name);
            }
        }
        return convertView;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }

    private CharSequence genItem(TCViewEditableProperty symbol) {
        String name = String.valueOf(symbol.name);
        if (entity == null) {
            return name;
        }
        TLYProperty property = entity.findProperty(name);
        CharSequence result;
        if (property == null) {
            result = name;
        } else {
            Object value = TLYOperator.getPropertyValue(property);
            if (value == null) {
                result = name;
            } else if (value.equals(true)) {
                result = name + " = 真";
            } else if (value.equals(false)) {
                result = name + " = 假";
            } else {
                result = name + " = " + value;
            }
        }
        return result;
    }

    static class GroupViewHolder {
        QiTextView titleView;
    }

    static class ChildViewHolder {
        QiTextView titleView;
    }
}
