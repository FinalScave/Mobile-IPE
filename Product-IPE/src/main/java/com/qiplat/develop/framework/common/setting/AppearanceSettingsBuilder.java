package com.qiplat.develop.framework.common.setting;

import android.app.Activity;
import android.widget.Toast;

import com.rapid.api.component.page.setting.SettingsPage;
import com.rapid.api.component.widget.item.ISettingGroupView;
import com.rapid.api.component.widget.item.ITextArrowItemView;
import com.rapid.api.component.widget.item.ITextSwitchItemView;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.setting.AppSettingKeys;
import com.rapid.api.framework.common.setting.AsSubSettingsInfo;
import com.rapid.api.framework.common.theme.AppTheme;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.qiplat.develop.R;
import com.rapid.android.ui.widget.dialog.BottomWheelDialog;
import com.qiplat.develop.framework.common.theme.DarkTheme;
import com.qiplat.develop.framework.common.theme.LightTheme;
import com.rapid.framework.data.SharedPreferences;

import java.lang.ref.WeakReference;

public class AppearanceSettingsBuilder extends InternalBaseSettingsBuilder {
    private final static String[] ENTRIES = {"1", "2"};

    private WeakReference<ITextSwitchItemView> appThemeSwitch;
    private WeakReference<ITextSwitchItemView> standaloneModeSwitch;
    private WeakReference<ITextArrowItemView> projectDisplayColumnArrow;

    @Override
    public String getParentId() {
        return ID_ROOT;
    }

    @Override
    public String getId() {
        return ID_APPEARANCE;
    }

    @Override
    public AsSubSettingsInfo getAsSubSettingsInfo() {
        return null;
    }

    @Override
    public void build(SettingsPage settingsPage) {
        ISettingGroupView appearanceGroup = settingsPage.getOrAddSettingGroup(
                getApplicationContext(), R.string.item_appearance_title);
        // 夜间模式
        ITextSwitchItemView appThemeSwitchView = appearanceGroup.addSwitchItem(
                getString(R.string.item_appearance_theme_dark),
                getString(R.string.item_appearance_theme_desc),
                getAppThemeService().isDarkTheme(),
                (view, isChecked) -> {
                    switchAppTheme();
                }
        );
        this.appThemeSwitch = new WeakReference<>(appThemeSwitchView);
        /*// 单机模式
        boolean useStandaloneUI = getService(CommonServiceKeys.STARTUP).useStandaloneUI();
        if (!AppConfig.isStudio() && !AppConfig.isTiecode() && !useStandaloneUI) {
            ITextSwitchItemView standaloneModeSwitchView = appearanceGroup.addSwitchItem(
                    getString(R.string.item_appearance_standalone),
                    getString(R.string.item_appearance_standalone_desc),
                    false,
                    (view, isChecked) -> {
                        switchStandaloneMode();
                    }
            );
            this.standaloneModeSwitch = new WeakReference<>(standaloneModeSwitchView);
        }*/
        // 项目展示列数
        SharedPreferences sharedPreferences = getSharedPreferences();
        int columnCount = sharedPreferences.getInt(
                AppSettingKeys.PROJECT_DISPLAY_COLUMN_COUNT, 2);
        ITextArrowItemView projectDisplayColumnArrowView = appearanceGroup.addArrowItem(
                getString(R.string.item_setting_project_column),
                getString(R.string.item_setting_project_column_desc),
                String.valueOf(columnCount),
                view -> {
                    showWheel(getActivity());
                }
        );
        this.projectDisplayColumnArrow = new WeakReference<>(projectDisplayColumnArrowView);
    }

    @Override
    public void dispose() {
        this.appThemeSwitch = null;
        this.standaloneModeSwitch = null;
        this.projectDisplayColumnArrow = null;
    }

    private void switchAppTheme() {
        AppThemeService appThemeProvider = getAppThemeService();
        AppTheme newAppTheme;
        String newEditorThemePath;
        if (appThemeProvider.getTheme().isDarkTheme()) {
            // 切换为白色主题
            newAppTheme = appThemeProvider.getTheme(LightTheme.ID);
            // 编辑器主题也要跟着切换为白色模式下的主题
            newEditorThemePath = getSharedPreferences().getString(AppSettingKeys.THEME_EDITOR_LIGHT);
        } else {
            // 切换为暗色主题
            newAppTheme = appThemeProvider.getTheme(DarkTheme.ID);
            // 编辑器主题也要跟着切换为暗色模式下的主题
            newEditorThemePath = getSharedPreferences().getString(AppSettingKeys.THEME_EDITOR_DARK);
        }
        appThemeProvider.setTheme(newAppTheme);
        if (newEditorThemePath != null) {
            getEditorThemeService().setTheme(newEditorThemePath);
        }
        appThemeProvider.playChangeModeAnimation();
    }

    private void switchStandaloneMode() {
        SharedPreferences preferences = getSharedPreferences();
        int toastTextRes = R.string.tip_standalone_enabled;
        if (!getService(CommonServiceKeys.STARTUP).useStandaloneUI()) {
            preferences.putBoolean(AppSettingKeys.USE_STANDALONE_UI, true);
        } else {
            preferences.putBoolean(AppSettingKeys.USE_STANDALONE_UI, false);
            toastTextRes = R.string.tip_standalone_disabled;
        }
        preferences.commit();
        Toast.makeText(getActivity(), toastTextRes, Toast.LENGTH_SHORT).show();
    }

    private void showWheel(Activity activity) {
        BottomWheelDialog interaction = new BottomWheelDialog(activity);
        interaction.setTitle(R.string.title_project_column_wheel);
        interaction.setEntries(ENTRIES);
        int columnCount = getSharedPreferences().getInt(
                AppSettingKeys.PROJECT_DISPLAY_COLUMN_COUNT, 2);
        String value = String.valueOf(columnCount);
        int index = 1;
        for (int i = 0; i < ENTRIES.length; i++) {
            if (ENTRIES[i].equals(value)) {
                index = i;
                break;
            }
        }
        interaction.setCurrentPosition(index);
        interaction.setOnConfirmListener(position -> {
            SharedPreferences sharedPreferences = getSharedPreferences();
            String countString = ENTRIES[position];
            int countInt = Integer.parseInt(countString);
            sharedPreferences.putInt(AppSettingKeys.PROJECT_DISPLAY_COLUMN_COUNT, countInt);
            sharedPreferences.commit();
            if (projectDisplayColumnArrow.get() != null) {
                projectDisplayColumnArrow.get().setDefaultText(countString);
            }
            Toast.makeText(activity, R.string.tip_project_column_wheel_ok, Toast.LENGTH_SHORT).show();
        });
        interaction.show();
    }
}
