package cn.tiecode.foundation.menu.code;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction;
import com.rapid.framework.data.DataHolder;
import com.rapid.util.android.ContextUtils;

import cn.tiecode.R;
import cn.tiecode.foundation.tool.LibGenerator;
import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.foundation.util.ContextLocal;

public class MakeShengLibMenuAction extends BaseDomainMenuAction {
    @Override
    public String getParentId() {
        return ID_PROJECT;
    }

    @Override
    public String getId() {
        return "makeShengLib";
    }

    @Override
    public String getTitle() {
        return "制作绳包";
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
        TiecodeProject project = (TiecodeProject) getProject();
        LibGenerator generator = new LibGenerator(getActivity(), project);
        generator.genLib(new LibGenerator.OnGenerateListener() {
            @Override
            public void onStart() {
                getService(DomainServiceKeys.PAGE).openBuildLogPage();
            }

            @Override
            public void onFinish() {
                //do nothing
            }
        });
    }
}
