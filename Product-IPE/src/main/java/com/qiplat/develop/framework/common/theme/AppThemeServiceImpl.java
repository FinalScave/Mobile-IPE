package com.qiplat.develop.framework.common.theme;

import androidx.appcompat.app.AppCompatDelegate;

import com.qiplat.develop.AppConfig;
import com.qiplat.develop.framework.AtomicAbilityController;
import com.rapid.api.ext.framework.BaseService;
import com.rapid.api.ext.framework.LazyService;
import com.rapid.api.framework.common.CommonActionKeys;
import com.rapid.api.framework.common.setting.AppSettingKeys;
import com.rapid.api.framework.common.theme.AppTheme;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public final class AppThemeServiceImpl extends LazyService implements AppThemeService {
    private AppTheme theme;
    private List<AppTheme> themes = new ArrayList<>();

    public AppThemeServiceImpl() {
        Rapid framework = Rapid.getInstance();
        framework.registerAction(
                CommonActionKeys.GOTO_LIGHT_MODE,
                new GotoLightModeActionImpl()
        );
        framework.registerAction(
                CommonActionKeys.GOTO_DARK_MODE,
                new GotoDarkModeActionImpl()
        );
        themes.add(new LightTheme());
        themes.add(new DarkTheme());
    }

    @Override
    public void doInitialize() {
        SharedPreferences sharedPreferences = getSharedPreferences();
        String id = sharedPreferences.getString(AppSettingKeys.THEME_APP_ID);
        if (id == null) {
            if (AppConfig.Feature.DEFAULT_THEME_APP_DARK) {
                id = DarkTheme.ID;
            } else {
                id = LightTheme.ID;
            }
        }
        AppTheme appTheme = getTheme(id);
        if (appTheme != null) {
            setTheme(appTheme);
        } else {
            if (AppConfig.Feature.DEFAULT_THEME_APP_DARK) {
                setTheme(new DarkTheme());
            } else {
                setTheme(new LightTheme());
            }
        }
    }

    @Override
    public List<AppTheme> getThemes() {
        return themes;
    }

    @Override
    public void addTheme(AppTheme theme) {
        if (
                AtomicAbilityController.isProhibited(
                        AppConfig.Feature.ENABLED_THEME_APP_REGISTRATION,
                        AtomicAbilityController.USURPATION_MEDIUM,
                        "Unsupported to add AppTheme: " + theme.getId()
                )
        ) {
            return;
        }
        themes.add(theme);
    }

    @Override
    public void setTheme(AppTheme theme) {
        this.theme = theme;
        if (theme.isDarkTheme()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
        SharedPreferences sharedPreferences = getSharedPreferences();
        sharedPreferences.putString(AppSettingKeys.THEME_APP_ID, theme.getId());
        sharedPreferences.commit();
    }

    @Override
    public AppTheme getTheme() {
        return theme;
    }

    @Override
    public AppTheme getTheme(String id) {
        for (AppTheme appTheme : themes) {
            if (appTheme.getId().equals(id)) {
                return appTheme;
            }
        }
        return null;
    }

    @Override
    public boolean isDarkTheme() {
        return theme.isDarkTheme();
    }

    @Override
    public void playChangeModeAnimation() {
        if (theme.isDarkTheme()) {
            gotoDarkMode();
        } else {
            gotoLightMode();
        }
    }

    private void gotoLightMode() {
        getFramework().performAction0(CommonActionKeys.GOTO_LIGHT_MODE);
    }

    private void gotoDarkMode() {
        getFramework().performAction0(CommonActionKeys.GOTO_DARK_MODE);
    }
}