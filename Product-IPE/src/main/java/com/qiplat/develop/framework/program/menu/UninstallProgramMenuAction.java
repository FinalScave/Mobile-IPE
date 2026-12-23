package com.qiplat.develop.framework.program.menu;

import android.graphics.drawable.Drawable;
import android.widget.Toast;

import com.qiplat.develop.R;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.framework.program.menu.BaseProgramMenuAction;
import com.rapid.api.graphics.icon.Icon;
import com.rapid.framework.program.ProgramManager;
import com.rapid.program.impl.manager.ProgramManagerImpl;
import com.rapid.framework.program.wrapper.ProgramWrapper;

public class UninstallProgramMenuAction extends BaseProgramMenuAction {

    @Override
    public String getId() {
        return ID_UNINSTALL;
    }

    @Override
    public String getTitle() {
        return getApplicationContext().getString(R.string.menu_plugin_uninstall);
    }

    @Override
    public Drawable getIcon() {
        Icon icon = getIconService().getIcon(IconService.PLUGIN_MENU_UNINSTALL);
        return icon.getDrawable();
    }

    @Override
    public void perform(ProgramWrapper<?,?,?> arg) {
        if (arg.isBuiltin()) {
            Toast.makeText(getApplicationContext(), R.string.tip_cannot_uninstall_plugin, Toast.LENGTH_SHORT).show();
        } else {
            ProgramManager pluginManager = ProgramManagerImpl.getInstance();
            pluginManager.uninstallProgram(arg);
            Toast.makeText(getActivity(), R.string.tip_plugin_uninstall_success, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean isEnabled(ProgramWrapper<?,?,?> arg) {
        return !arg.isBuiltin();
    }
}
