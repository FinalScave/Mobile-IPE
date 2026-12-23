package com.qiplat.develop.framework.program.menu;

import android.graphics.drawable.Drawable;

import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.framework.program.menu.BaseProgramMenuAction;
import com.rapid.api.graphics.icon.Icon;
import com.qiplat.develop.R;
import com.rapid.framework.program.android.DvmPluginWrapper;
import com.rapid.framework.program.wrapper.ProgramWrapper;

@Deprecated
public class EnterSettingMenuAction extends BaseProgramMenuAction {

    @Override
    public String getId() {
        return ID_SETTING;
    }

    @Override
    public String getTitle() {
        return getApplicationContext().getString(R.string.menu_plugin_setting);
    }

    @Override
    public Drawable getIcon() {
        Icon icon = getIconService().getIcon(IconService.PLUGIN_MENU_SETTING);
        return icon.getDrawable();
    }

    @Override
    public void perform(ProgramWrapper<?,?,?> arg) {
        /*PluginWrapper wrapper = (PluginWrapper) arg;
        Activity activity = getActivity();
        PluginSettingManager provider = wrapper.getProgram().getSettingManager();
        if (provider == null) {
            Toast.makeText(activity, R.string.tip_plugin_setting_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(activity, PluginSettings.class);
        ProgramManager manager = getProgramManager();
        int index = manager.indexOfProgram(wrapper);
        if (index == -1) {
            return;
        }
        intent.putExtra(IntentKeys.PROGRAM_INDEX, index);
        ((AnimActionablePage) activity).mStartActivity(intent);*/
    }

    @Override
    public boolean isEnabled(ProgramWrapper<?, ?, ?> arg) {
        return arg instanceof DvmPluginWrapper;
    }
}
