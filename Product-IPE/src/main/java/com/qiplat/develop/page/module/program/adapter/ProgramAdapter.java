package com.qiplat.develop.page.module.program.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.qiplat.develop.DefaultPlugins;
import com.qiplat.develop.R;
import com.qiplat.develop.framework.program.menu.ProgramMenuServiceImpl;
import com.qiplat.open.ui.util.DensityUtils;
import com.qiplat.open.ui.util.VibratorUtils;
import com.qiplat.open.ui.widget.menu.QiPopupMenu;
import com.rapid.android.ui.widget.menu.MenuItem;
import com.rapid.api.Platform;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.theme.AppTheme;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.rapid.api.framework.common.theme.style.ItemViewSetter;
import com.rapid.api.framework.program.menu.ProgramMenuAction;
import com.rapid.api.framework.program.menu.ProgramMenuService;
import com.rapid.framework.Rapid;
import com.rapid.framework.extension.SafeCommand;
import com.rapid.framework.program.wrapper.ProgramWrapper;
import com.rapid.util.android.ContextUtils;
import com.rapid.util.android.DrawableCreator;

import java.util.ArrayList;
import java.util.List;

public class ProgramAdapter extends BaseAdapter {

    private final Context context;
    private final List<ProgramWrapper<?, ?, ?>> wrappers;
    private final QiPopupMenu menu;
    private Drawable stateOnDrawable;
    private Drawable stateOffDrawable;

    public ProgramAdapter(Context context, List<ProgramWrapper<?, ?, ?>> wrappers) {
        this.context = context;
        this.wrappers = wrappers;
        this.menu = new QiPopupMenu(context);
        this.stateOnDrawable = ContextUtils.getDrawable(context, R.drawable.btn_plugin_state_on);
        this.stateOffDrawable = ContextUtils.getDrawable(context, R.drawable.btn_plugin_state_off);
    }

    @Override
    public int getCount() {
        return wrappers.size();
    }

    @Override
    public ProgramWrapper<?, ?, ?> getItem(int position) {
        return wrappers.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @SuppressLint("SetTextI18n")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = View.inflate(context, R.layout.item_plugin, null);
            holder.bgView = convertView.findViewById(R.id.item_plugin_bg);
            holder.pluginName = convertView.findViewById(R.id.plugin_name_tv);
            holder.pluginDefaultText = convertView.findViewById(R.id.plugin_default_tv);
            holder.pluginMenuButton = convertView.findViewById(R.id.plugin_menu);
            holder.pluginNote = convertView.findViewById(R.id.plugin_note_tv);
            holder.pluginVersion = convertView.findViewById(R.id.plugin_version_tv);
            holder.pluginAuthor = convertView.findViewById(R.id.plugin_author_tv);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        initViewStyles(holder);
        ProgramWrapper<?, ?, ?> wrapper = getItem(position);
        holder.pluginName.setText(wrapper.getModel().getName());
        holder.pluginNote.setText(wrapper.getModel().getDescription());
        holder.pluginVersion.setText(
                context.getString(R.string.text_plugin_version, wrapper.getModel().getVersionName())
        );
        holder.pluginAuthor.setText(
                context.getString(R.string.text_plugin_author, wrapper.getModel().getVendor().name)
        );
        // 设置插件状态
        setPluginState(wrapper, holder);
        initViewStyles(holder);
        // 插件菜单设置
        if (wrapper.isBuiltin() || DefaultPlugins.isInternalPlugin(wrapper.getModel().getId())) {
            holder.pluginMenuButton.setVisibility(View.GONE);
        } else {
            holder.pluginMenuButton.setVisibility(View.VISIBLE);
            holder.pluginMenuButton.setOnClickListener(view -> {
                showPluginMenu(holder, wrapper, position);
            });
        }
        return convertView;
    }

    private void initViewStyles(ViewHolder holder) {
        AppThemeService appThemeProvider = Rapid.getInstance().getService(CommonServiceKeys.APP_THEME);
        AppTheme appTheme = appThemeProvider.getTheme();
        int colorPrimary = appTheme.getColor(AppTheme.COLOR_PRIMARY);
        if (colorPrimary != 0) {
            this.stateOnDrawable = DrawableCreator.createRoundShape(
                    DensityUtils.dipToPx(context, 4),
                    colorPrimary
            );
        }
        ItemViewSetter itemViewSetter = appTheme.getItemViewSetter();
        SafeCommand.runUnstable(itemViewSetter, setter -> {
            setter.setContentView(holder.bgView);
            setter.setPrimaryTextView(holder.pluginName);
            setter.setSecondaryTextView(holder.pluginNote);
            setter.setSmallTextView(holder.pluginAuthor);
            setter.setSmallTextView(holder.pluginVersion);
        });
    }

    private void showPluginMenu(ViewHolder holder, ProgramWrapper<?, ?, ?> wrapper, int position) {
        ProgramMenuService provider = Platform.getService(ProgramMenuServiceImpl.KEY);
        List<ProgramMenuAction> actions = provider.getMenuActions();
        List<MenuItem> items = new ArrayList<>();
        for (ProgramMenuAction action : actions) {
            Boolean enabled = SafeCommand.runWithArg(
                    action,
                    wrapper,
                    new SafeCommand.ValueCommander2<ProgramMenuAction, ProgramWrapper<?, ?, ?>, Boolean>() {
                        @Override
                        public Boolean apply(ProgramMenuAction obj, ProgramWrapper<?, ?, ?> arg) {
                            return obj.isEnabled(arg);
                        }
                    }
            );
            if (enabled) {
                items.add(MenuItem.fromAction(action));
            }
        }
        if (items.isEmpty()) {
            return;
        }
        VibratorUtils.click(context);
        menu.atView(holder.pluginMenuButton)
                .setItems(items)
                .setOnMenuItemClickListener(item -> {
                    ProgramMenuAction action = provider.getMenuAction(item.getId());
                    SafeCommand.exec(action, obj -> obj.perform(wrapper));
                    notifyDataSetChanged();
                })
                .show();
    }

    private void setPluginState(ProgramWrapper<?, ?, ?> wrapper, ViewHolder holder) {
        if (wrapper.isEnabled()) {
            holder.pluginDefaultText.setBackgroundDrawable(stateOnDrawable);
        } else {
            holder.pluginDefaultText.setBackgroundDrawable(stateOffDrawable);
        }
    }

    static class ViewHolder {
        ViewGroup bgView;
        AppCompatTextView pluginName;
        AppCompatTextView pluginNote;
        AppCompatTextView pluginVersion;
        AppCompatTextView pluginAuthor;
        LinearLayoutCompat pluginMenuButton;
        AppCompatTextView pluginDefaultText;
    }
}
