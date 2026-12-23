package cn.tiecode.foundation.menu.code;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.framework.domain.menu.BaseDomainMenuAction;
import com.rapid.framework.data.DataHolder;
import com.rapid.util.android.ContextUtils;
import com.tiecode.setting.TlbSettingBuilder;

import cn.tiecode.R;
import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.foundation.util.ContextLocal;

public class ManageShengLibMenuAction extends BaseDomainMenuAction {
    @Override
    public String getParentId() {
        return ID_ROOT;
    }

    @Override
    public String getId() {
        return "manageShengLib";
    }

    @Override
    public String getTitle() {
        return "管理绳包";
    }

    @Override
    public Drawable getIcon() {
        Context context = ContextLocal.currentContext();
        return ContextUtils.getDrawable(context, R.drawable.ic_menu_tiecode_lib_gen);
    }

    @Override
    public boolean isEnabled(DataHolder arg) {
        return getProject() instanceof TiecodeProject;
    }

    @Override
    public void perform(DataHolder arg) {
        openSettingsPage(TlbSettingBuilder.ID);
    }
}
