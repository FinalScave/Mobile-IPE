package cn.tiecode.foundation.menu.code;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.framework.domain.menu.BaseDomainMenuAction;
import com.rapid.framework.data.DataHolder;
import com.rapid.util.android.ContextUtils;

import cn.tiecode.R;
import cn.tiecode.foundation.page.CryptoPage;
import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.foundation.util.ContextLocal;

public class CryptoMenuAction extends BaseDomainMenuAction {

    @Override
    public String getParentId() {
        return ID_TOOL;
    }

    @Override
    public String getId() {
        return "crypto";
    }

    @Override
    public String getTitle() {
        return "加密解密";
    }

    @Override
    public Drawable getIcon() {
        Context context = ContextLocal.currentContext();
        return ContextUtils.getDrawable(context, R.drawable.ic_tool_crypto);
    }

    @Override
    public boolean isEnabled(DataHolder arg) {
        return getProject() instanceof TiecodeProject;
    }

    @Override
    public void perform(DataHolder arg) {
        startPluginPage(CryptoPage.class);
    }
}
