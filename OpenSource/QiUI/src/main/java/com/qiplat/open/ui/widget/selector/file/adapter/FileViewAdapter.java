package com.qiplat.open.ui.widget.selector.file.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.core.content.ContextCompat;

import com.qiplat.open.ui.R;
import com.qiplat.open.ui.widget.selector.file.DefaultIconProvider;
import com.qiplat.open.ui.widget.selector.file.FileItem;
import com.qiplat.open.ui.widget.selector.file.IconProvider;

import java.util.List;

public class FileViewAdapter extends BaseAdapter {

    private OnFileHolderLoadListener onFileHolderLoadListener;
    private final List<FileItem> files;
    private final Context context;
    private boolean controlEnabled = true;
    private IconProvider iconProvider;

    public FileViewAdapter(Context context, List<FileItem> files) {
        this.context = context;
        this.files = files;
        this.iconProvider = new DefaultIconProvider(context);
    }

    public void setIconProvider(IconProvider provider) {
        this.iconProvider = provider;
    }

    public void setControlItemEnabled(boolean enabled) {
        this.controlEnabled = enabled;
    }

    @Override
    public int getCount() {
        return files.size() + (controlEnabled ? 2 : 1);
    }

    @Override
    public FileItem getItem(int position) {
        return files.get(position - (controlEnabled ? 2 : 1));
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @SuppressLint("SetTextI18n")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        FileHolder holder;
        if (convertView == null) {
            holder = new FileHolder();
            convertView = View.inflate(context, R.layout.item_file_selector, null);
            holder.fileIconView = convertView.findViewById(R.id.file_icon);
            holder.fileNameView = convertView.findViewById(R.id.file_name);
            convertView.setTag(holder);
        } else {
            holder = (FileHolder) convertView.getTag();
        }
        int primaryColor = ContextCompat.getColor(context, R.color.colorPrimary);
        if (controlEnabled) {
            if (position == 0) {
                Drawable drawable = iconProvider.getControlActionIcon();
                drawable.setTint(primaryColor);
                holder.loadIcon(drawable);
                holder.setText(R.string.text_file_selector_action);
            } else if (position == 1) {
                Drawable drawable = iconProvider.getControlUpwardIcon();
                drawable.setTint(primaryColor);
                holder.loadIcon(drawable);
                holder.setText(R.string.text_file_selector_upward);
            } else {
                loadFileItem(holder, position);
            }
        } else {
            if (position == 0) {
                Drawable upwardIcon = iconProvider.getControlUpwardIcon();
                upwardIcon.setTint(primaryColor);
                holder.loadIcon(upwardIcon);
                holder.setText(R.string.text_file_selector_upward);
            } else {
                loadFileItem(holder, position);
            }
        }
        return convertView;
    }

    private void loadFileItem(FileHolder holder, int position) {
        FileItem file = files.get(position - (controlEnabled ? 2 : 1));
        if (file.isDirectory()) {
            Drawable icon = iconProvider.getDefaultDirectoryIcon();
            holder.loadIcon(icon);
        } else {
            Drawable fileIcon = iconProvider.provideIcon(file);
            if (fileIcon == null) {
                fileIcon = iconProvider.getDefaultFileIcon();
            }
            holder.loadIcon(fileIcon);
        }
        holder.setText(file.getName());
        if (onFileHolderLoadListener != null) {
            onFileHolderLoadListener.onLoad(holder, file);
        }
    }

    public void setOnFileHolderLoadListener(OnFileHolderLoadListener onFileHolderLoadListener) {
        this.onFileHolderLoadListener = onFileHolderLoadListener;
    }

    public interface OnFileHolderLoadListener {
        void onLoad(FileHolder holder, FileItem file);
    }
}
