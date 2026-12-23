package cn.tiecode.foundation.menu.code;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;
import com.rapid.framework.data.DataHolder;
import com.rapid.util.android.ContextUtils;

import cn.tiecode.R;
import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.foundation.tool.ProjectCleaner;
import cn.tiecode.foundation.util.ContextLocal;

public class ClearCacheMenuAction extends BaseDomainMenuAction {

    @Override
    public String getParentId() {
        return ID_PROJECT;
    }

    @Override
    public String getId() {
        return "clearCache";
    }

    @Override
    public String getTitle() {
        return "清理缓存";
    }

    @Override
    public Drawable getIcon() {
        Context context = ContextLocal.currentContext();
        return ContextUtils.getDrawable(context, R.drawable.ic_menu_tiecode_clean);
    }

    @Override
    public boolean isEnabled(DataHolder arg) {
        return getProject() instanceof TiecodeProject;
    }

    @Override
    public void perform(DataHolder arg) {
        TiecodeProject project = (TiecodeProject) getProject();
        Logger logger = project.getLogger();
        ProjectCleaner cleaner = new ProjectCleaner(project, logger);
        cleaner.clean(new ProjectCleaner.OnCleanListener() {
            @Override
            public void onStart() {
                runUI(() -> {
                    getService(DomainServiceKeys.PAGE).openBuildLogPage();
                });
                logger.info("开始清理缓存...");
            }

            @Override
            public void onFinish() {
            TreeNode<PSObject> buildNode = getService(ProjectServiceKeys.STRUCTURE).getNodeByPath(
                        project.getName() + "/" + TiecodeProject.BUILD_DIR_NAME);
                if (buildNode != null) {
                    runUI(() -> {
                        getService(ProjectServiceKeys.STRUCTURE).notifyDelete(buildNode);
                    });
                }
            }
        });
    }
}
