package com.qiplat.develop.page.project.create.adapter;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.qiplat.develop.R;
import com.qiplat.open.ui.module.image.QiImageView;
import com.qiplat.open.ui.module.text.QiTextView;
import com.rapid.api.project.TypeDescription;
import com.rapid.api.project.ProjectManager;

import java.util.List;

public class ProjectTypeAdapter extends BaseAdapter {

    private final Context context;
    private final List<ProjectManager<?>> projectManagers;

    public ProjectTypeAdapter(Context context, List<ProjectManager<?>> projectManagers) {
        this.context = context;
        this.projectManagers = projectManagers;
    }

    @Override
    public int getCount() {
        return projectManagers.size();
    }

    @Override
    public ProjectManager<?> getItem(int position) {
        return projectManagers.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = LayoutInflater.from(context).inflate(R.layout.item_project_type, null);
            holder.icon = convertView.findViewById(R.id.project_type_icon);
            holder.title = convertView.findViewById(R.id.project_type_title);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        ProjectManager<?> projectManager = getItem(position);
        TypeDescription typeDescription = projectManager.getTypeDescription();
        Drawable drawable = typeDescription.getIcon();
        if (drawable != null) {
            holder.icon.setImageDrawable(drawable);
        } else {
            holder.icon.setImageResource(R.drawable.ic_project_type_default);
        }
        holder.title.setText(typeDescription.getName());
        return convertView;
    }

    static class ViewHolder {
        QiImageView icon;
        QiTextView title;
    }
}
