package com.qiplat.develop.framework.program.menu;

import android.graphics.drawable.Drawable;
import android.widget.Toast;

import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.framework.program.menu.BaseProgramMenuAction;
import com.rapid.api.graphics.icon.Icon;
import com.qiplat.develop.R;
import com.rapid.framework.program.wrapper.AbstractProgramWrapper;
import com.rapid.framework.program.wrapper.ProgramWrapper;

import org.json.JSONException;

import java.io.IOException;

public class StartProgramMenuAction extends BaseProgramMenuAction {

    @Override
    public String getId() {
        return ID_START;
    }

    @Override
    public String getTitle() {
        return getApplicationContext().getString(R.string.menu_plugin_start);
    }

    @Override
    public Drawable getIcon() {
        Icon icon = getIconService().getIcon(IconService.PLUGIN_MENU_START);
        return icon.getDrawable();
    }

    @Override
    public void perform(ProgramWrapper<?,?,?> arg) {
        try {
            ((AbstractProgramWrapper<?, ?, ?>)arg).setEnabled(true);
            Toast.makeText(getActivity(), R.string.tip_plugin_start_success, Toast.LENGTH_SHORT).show();
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean isEnabled(ProgramWrapper<?,?,?> arg) {
        if (arg.isBuiltin() || arg.isEnabled()) {
            return false;
        }
        return true;
    }
}
