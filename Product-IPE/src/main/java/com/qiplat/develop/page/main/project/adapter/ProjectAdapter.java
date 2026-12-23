package com.qiplat.develop.page.main.project.adapter;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.preview.ProjectPreview;
import com.qiplat.develop.R;

import java.util.List;

/**
 * @author Tiecode Project Team
 * @description 工程列表适配器
 * @date 2020/10/21 1:21 PM
 */
public class ProjectAdapter extends BaseQuickAdapter<ProjectPreview, ProjectViewHolder> {

    private ProjectFramework projectFramework = Platform.getProjectFramework();
    private OnItemClickListener onItemClickListener = null;
    private OnItemLongClickListener onItemLongClickListener = null;

    public ProjectAdapter(int layoutResId, List<ProjectPreview> data) {
        super(layoutResId, data);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.onItemLongClickListener = listener;
    }

    @Override
    protected void convert(ProjectViewHolder holder, ProjectPreview item) {
        holder.setAppName(item.getName());
        holder.setModifiedTime(item.lastModified());
        ViewGroup layout = holder.<ViewGroup>getView(R.id.project_item_layout);

        ProjectManager<?> projectManager = projectFramework.getManager(item.getTypeId());
        if (projectManager == null) {
            holder.setIcon(R.drawable.ic_project_type_unknown);
        } else {
            holder.setExtra(projectManager.getTypeDescription().getConfirmation());
            Drawable drawable = projectManager.getTypeDescription().getIcon();
            if (drawable != null) {
                holder.setIcon(drawable);
            } else {
                holder.setIcon(R.drawable.ic_project_type_default);
            }
        }
        layout.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(item, projectManager);
            }
        });
        layout.setOnLongClickListener(v -> {
            if (onItemLongClickListener != null) {
                onItemLongClickListener.onItemLongClick(item, projectManager, layout);
            }
            return true;
        });
    }

    @NonNull
    @Override
    protected ProjectViewHolder createBaseViewHolder(@NonNull View view) {
        return new ProjectViewHolder(view);
    }

    public interface OnItemClickListener {
        void onItemClick(ProjectPreview preview, ProjectManager<?> manager);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(ProjectPreview preview, ProjectManager<?> projectManager, View view);
    }
}