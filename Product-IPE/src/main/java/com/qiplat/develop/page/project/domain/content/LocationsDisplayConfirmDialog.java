package com.qiplat.develop.page.project.domain.content;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.api.Platform;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.window.WindowService;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.graphics.icon.Icon;
import com.rapid.framework.data.document.Location;
import com.rapid.framework.data.document.Position;
import com.qiplat.develop.R;
import com.qiplat.open.ui.module.image.QiImageView;
import com.qiplat.open.ui.module.text.QiTextView;
import com.rapid.util.net.URIUtils;
import com.rapid.framework.Rapid;
import com.rapid.framework.vfs.VirtualFile;

import java.util.List;

public class LocationsDisplayConfirmDialog extends QiBottomDialog {

    private RecyclerView recyclerView;
    private ReferenceItemAdapter adapter;

    public LocationsDisplayConfirmDialog(Context context) {
        super(context);
        initViews(context);
    }

    private void initViews(Context context) {
        this.recyclerView = new RecyclerView(context);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        this.adapter = new ReferenceItemAdapter(R.layout.item_reference_location);
        recyclerView.setAdapter(adapter);
        setContentView(recyclerView);
    }

    public void setLocations(List<Location> locations) {
        adapter.setNewInstance(locations);
    }

    static class ReferenceItemAdapter extends BaseQuickAdapter<Location, ReferenceItemViewHolder> {

        public ReferenceItemAdapter(int layoutResId) {
            super(layoutResId);
        }

        @Override
        protected void convert(ReferenceItemViewHolder viewHolder, Location location) {
            VirtualFile virtualFile = location.virtualFile;
            String suffix = URIUtils.getURISuffix(virtualFile.asURI());
            IconService iconProvider = Platform.getService(CommonServiceKeys.ICON);
            Icon icon = iconProvider.getFileIcon(suffix);
            viewHolder.setIcon(icon.getDrawable());
            viewHolder.setTitle(virtualFile.getName());
            View rootView = viewHolder.getView(R.id.item_reference_root);
            setOnClickListener(rootView, location);
        }

        private void setOnClickListener(View rootView, Location location) {
            rootView.setOnClickListener(v -> {
                WindowService provider = Rapid.getInstance().getService(DomainServiceKeys.WINDOW);
                Window window = provider.openVirtualFile(location.virtualFile);
                if (window instanceof Editor) {
                    Position start = location.range.start;
                    ((Editor) window).gotoPosition(start.line, start.character);
                }
            });
        }
    }

    static class ReferenceItemViewHolder extends BaseViewHolder {
        public ReferenceItemViewHolder(View view) {
            super(view);
        }

        public void setIcon(Drawable drawable) {
            QiImageView view = getView(R.id.item_reference_icon);
            view.setImageDrawable(drawable);
        }

        public void setIcon(int resId) {
            QiImageView view = getView(R.id.item_reference_icon);
            view.setImageResource(resId);
        }

        public void setTitle(String text) {
            QiTextView view = getView(R.id.item_reference_title);
            view.setText(text);
        }
    }
}
