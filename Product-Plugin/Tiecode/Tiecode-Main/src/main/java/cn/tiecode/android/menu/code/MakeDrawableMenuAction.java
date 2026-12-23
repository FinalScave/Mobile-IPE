package cn.tiecode.android.menu.code;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;

import androidx.annotation.Nullable;

import com.rapid.api.framework.domain.menu.BaseDomainMenuAction;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.ProjectStructureService;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;
import com.rapid.framework.data.DataHolder;
import com.rapid.util.android.ContextUtils;

import cn.tiecode.R;
import cn.tiecode.android.page.EditXMLDrawablePage;
import cn.tiecode.foundation.project.TiecodeProjectManager;
import cn.tiecode.foundation.util.ContextLocal;

public class MakeDrawableMenuAction extends BaseDomainMenuAction {
    public final static int REQUEST_CREATE_DRAWABLE = -1998;

    @Override
    public String getParentId() {
        return ID_TOOL;
    }

    @Override
    public String getId() {
        return "makeDrawable";
    }

    @Override
    public String getTitle() {
        return "组件样式制作";
    }

    @Override
    public Drawable getIcon() {
        Context context = ContextLocal.currentContext();
        return ContextUtils.getDrawable(context, R.drawable.ic_tool_drawable_make);
    }

    @Override
    public boolean isEnabled(DataHolder arg) {
        ProjectManager<?> projectManager = getProjectFramework().getActiveManager();
        return (projectManager instanceof TiecodeProjectManager);
    }

    @Override
    public void perform(DataHolder arg) {
        startPluginPageForResult(EditXMLDrawablePage.class, REQUEST_CREATE_DRAWABLE, this::onActivityResult);
    }

    private void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode != REQUEST_CREATE_DRAWABLE) {
            return;
        }
        if (resultCode != Activity.RESULT_OK) {
            return;
        }
        ProjectStructureService structureService = getService(ProjectServiceKeys.STRUCTURE);
        TreeNode<PSObject> styleNode = structureService.getNodeByPath(getProject().getName() + "/样式");
        structureService.notifyRefreshNode(styleNode);
    }
}
