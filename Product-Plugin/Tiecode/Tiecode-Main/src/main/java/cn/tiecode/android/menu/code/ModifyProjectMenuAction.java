package cn.tiecode.android.menu.code;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;

import com.rapid.api.framework.domain.menu.BaseDomainMenuAction;
import com.rapid.framework.data.DataHolder;
import com.rapid.util.android.ContextUtils;

import cn.tiecode.R;
import cn.tiecode.android.page.TieModifyPropertyPage;
import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.foundation.util.ContextLocal;

public class ModifyProjectMenuAction extends BaseDomainMenuAction {
    @Override
    public String getParentId() {
        return ID_PROJECT;
    }

    @Override
    public String getId() {
        return "modifyProject";
    }

    @Override
    public String getTitle() {
        return "修改属性";
    }

    @Override
    public Drawable getIcon() {
        Context context = ContextLocal.currentContext();
        return ContextUtils.getDrawable(context, R.drawable.ic_android_project_property);
    }

    @Override
    public boolean isEnabled(DataHolder arg) {
        return getProject() instanceof TiecodeAppProject;
    }

    @Override
    public void perform(DataHolder arg) {
        Intent intent = new Intent(getActivity(), TieModifyPropertyPage.class);
        getActivity().startActivity(intent);
    }
}
