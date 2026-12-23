package com.qiplat.develop.framework.domain.editor.symbol;

import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.qiplat.develop.R;
import com.qiplat.open.ui.module.image.QiImageView;
import com.qiplat.open.ui.module.text.QiTextView;
import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.graphics.icon.Icon;
import com.rapid.api.lang.engine.symbol.SymbolInfo;
import com.rapid.framework.data.document.Location;
import com.rapid.util.file.FileUtils;

public class SymbolItemAdapter extends BaseQuickAdapter<SymbolInfo, SymbolItemAdapter.SymbolItemViewHolder> {

    private OnLocationClickListener listener;

    public SymbolItemAdapter(int layoutResId) {
        super(layoutResId);
    }

    public void setOnLocationClickListener(OnLocationClickListener listener) {
        this.listener = listener;
    }

    @Override
    protected void convert(SymbolItemViewHolder viewHolder, SymbolInfo info) {
        Location location = info.location;
        IconService iconProvider = Platform.getService(CommonServiceKeys.ICON);
        Icon icon = iconProvider.getFileIcon(location.virtualFile.getExtension());
        viewHolder.setIcon(icon.getDrawable());
        String path = location.virtualFile.getPath();
        String projectPath = Platform.getSystemPath().getPublicPath(PublicPath.PROJECTS);
        viewHolder.setTitle(FileUtils.relativePath(projectPath, path));
        viewHolder.setDescription("In: " + info.containerName
                + "(Line: " + (location.range.start.line + 2) + ")");
        View rootView = viewHolder.getView(R.id.item_symbol_root);
        rootView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClick(location);
            }
        });
    }

    @NonNull
    @Override
    protected SymbolItemViewHolder createBaseViewHolder(@NonNull View view) {
        return new SymbolItemViewHolder(view);
    }

    public static class SymbolItemViewHolder extends BaseViewHolder {
        public SymbolItemViewHolder(View view) {
            super(view);
        }

        public void setIcon(Drawable drawable) {
            QiImageView view = getView(R.id.item_symbol_icon);
            view.setImageDrawable(drawable);
        }

        public void setIcon(int resId) {
            QiImageView view = getView(R.id.item_symbol_icon);
            view.setImageResource(resId);
        }

        public void setTitle(String text) {
            QiTextView view = getView(R.id.item_symbol_title);
            view.setText(text);
        }

        public void setDescription(String text) {
            QiTextView view = getView(R.id.item_symbol_desc);
            view.setText(text);
        }
    }

    public interface OnLocationClickListener {
        void onClick(Location location);
    }
}