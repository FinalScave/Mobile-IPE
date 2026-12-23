package com.qiplat.develop.framework.common.setting;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.rapid.api.component.page.AnimActionablePage;
import com.rapid.api.component.page.setting.SettingsPage;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.api.component.widget.item.ISettingGroupView;
import com.rapid.api.component.widget.item.ITextArrowItemView;
import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.api.framework.common.setting.AsSubSettingsInfo;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.qiplat.develop.R;
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog;
import com.qiplat.develop.page.module.file.FileSelect;
import com.qiplat.develop.page.module.setting.editor.AdjustEditorTheme;

import java.lang.ref.WeakReference;
import java.util.List;

public class EditorSettingsBuilder extends InternalBaseSettingsBuilder {
    private final static int REQUEST_SELECT_EDITOR_THEME = 1;
    private WeakReference<ITextArrowItemView> selectEditorThemeArrow;
    private WeakReference<ITextArrowItemView> exportEditorThemeArrow;
    private WeakReference<ITextArrowItemView> importEditorThemeArrow;

    @Override
    public String getParentId() {
        return ID_ROOT;
    }

    @Override
    public String getId() {
        return ID_EDITOR;
    }

    @Override
    public AsSubSettingsInfo getAsSubSettingsInfo() {
        return new AsSubSettingsInfo(
                getApplicationContext(),
                R.string.setting_group_platform,
                R.string.item_editor,
                R.string.item_editor_desc
        );
    }

    @Override
    public void build(SettingsPage settingsPage) {
        ISettingGroupView editorGroup =
                settingsPage.getOrAddSettingGroup(getApplicationContext(), R.string.setting_group_theme);
        // 设置编辑器主题
        ITextArrowItemView selectEditorThemeView = editorGroup.addArrowItem(
                getString(R.string.item_editor_theme),
                getString(R.string.item_editor_theme_desc),
                getEditorThemeService().getTheme().getName(),
                v -> {
                    chooseEditorThemeAction();
                }
        );
        this.selectEditorThemeArrow = new WeakReference<>(selectEditorThemeView);
        // 导出编辑器主题
        ITextArrowItemView exportEditorThemeView = editorGroup.addArrowItem(
                getString(R.string.item_editor_theme_export),
                getString(R.string.item_editor_theme_export_desc),
                v -> {
                    exportEditorTheme();
                }
        );
        this.exportEditorThemeArrow = new WeakReference<>(exportEditorThemeView);
        // 导入编辑器主题
        ITextArrowItemView importEditorThemeView = editorGroup.addArrowItem(
                getString(R.string.item_editor_theme_import),
                getString(R.string.item_editor_theme_import_desc),
                v -> {
                    selectEditorThemeForImporting();
                }
        );
        this.importEditorThemeArrow = new WeakReference<>(importEditorThemeView);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (resultCode != Activity.RESULT_OK) {
            return;
        }
        if (requestCode == REQUEST_SELECT_EDITOR_THEME && data != null) {
            String path = data.getStringExtra(IntentKeys.FILE_SELECTION_RESULT);
            if (path == null) {
                return;
            }
            if (getEditorThemeService().importTheme(path)) {
                Toast.makeText(getActivity(), R.string.tip_import_theme_success, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getActivity(), R.string.tip_import_theme_fail, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void dispose() {
        this.selectEditorThemeArrow = null;
        this.exportEditorThemeArrow = null;
        this.importEditorThemeArrow = null;
    }

    /**
     * @noinspection unchecked
     */
    private void chooseEditorThemeAction() {
        List<EditorTheme> themes = getEditorThemeService().getThemes();
        QiBottomListDialog dialog =  QiBottomListDialog.make(getActivity());
        dialog.setTitle(R.string.dialog_title_choose_theme);
        dialog.setContentItems(themes, EditorTheme::getName, (parent, view, position, id) -> {
            EditorTheme theme = themes.get(position);
            EditorThemeService editorThemeProvider = getEditorThemeService();
            editorThemeProvider.setTheme(theme);
            if (selectEditorThemeArrow.get() != null) {
                selectEditorThemeArrow.get().setDefaultText(theme.getName());
            }
            dialog.dismiss();
        });
        dialog.setPositiveButton(R.string.dialog_button_editor_theme_ok, v -> {
            Activity activity = getActivity();
            Intent intent = new Intent(activity, AdjustEditorTheme.class);
            ((AnimActionablePage) activity).mStartActivity(intent);
            dialog.dismiss();
        });
        dialog.setExtraButton(R.string.dialog_button_editor_theme_extra, v -> {
            Activity activity = getActivity();
            Intent intent = new Intent(activity, AdjustEditorTheme.class);
            intent.putExtra(AdjustEditorTheme.IS_MODIFY_MODE, true);
            ((AnimActionablePage) activity).mStartActivity(intent);
            dialog.dismiss();
        });
        dialog.setNegativeButton(R.string.text_cancel, v -> {
            dialog.dismiss();
        });
        dialog.show();
    }

    private void exportEditorTheme() {
        if (getEditorThemeService().exportTheme()) {
            Toast.makeText(
                    getActivity(),
                    R.string.tip_editor_theme_export_success,
                    Toast.LENGTH_SHORT
            ).show();
        } else {
            Toast.makeText(
                    getActivity(),
                    R.string.tip_editor_theme_export_fail,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    /** @noinspection unchecked*/
    private void selectEditorThemeForImporting() {
        Activity activity = getActivity();
        Intent intent = new Intent(activity, FileSelect.class);
        intent.putExtra(
                IntentKeys.FILE_SELECTION_FILTER_SUFFIX,
                new String[] {FileSuffixes.EDITOR_THEME_PACKAGE}
        );
        ((AnimActionablePage) activity).mStartActivityForResult(intent, REQUEST_SELECT_EDITOR_THEME);
    }
}
