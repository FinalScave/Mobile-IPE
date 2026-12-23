package cn.tiecode.foundation.project.component;

import com.rapid.api.Platform;
import com.rapid.api.framework.DataKeys;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.project.Project;
import com.rapid.api.project.component.BaseComponent;
import com.rapid.api.project.component.Component;
import com.rapid.api.project.component.PersistenceConfig;
import com.rapid.api.project.component.StatePersistent;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import java.io.File;

import cn.tiecode.foundation.project.TiecodeProject;

/**
 * 工程首次打开，判断是否打开 '初始代码.t' 文件的组件
 */
public class FirstTimeOpening extends BaseComponent implements StatePersistent<FirstTimeOpening> {
    private boolean isFirstTimeOpening = true;

    @Override
    public void didOpenProject(Project project) {
        if (isFirstTimeOpening) {
            isFirstTimeOpening = false;
            TiecodeProject tiecodeProject = (TiecodeProject) project;
            File initCodeFile = tiecodeProject.getChildFile("源代码/初始代码.t");
            if (initCodeFile.exists()) {
                Platform.runUI(() -> {
                    Platform.getData(DataKeys.WINDOWS).openWindow(new LocalVirtualFile(initCodeFile));
                    Platform.getService(ServiceKeys.PAGE).getStructurePage().expandPath(project.getName() + "/源代码");
                });
            }
        }
    }

    @Override
    public void dispose() {

    }

    @Override
    public FirstTimeOpening getState() {
        return this;
    }

    @Override
    public void loadState(FirstTimeOpening state) {
        this.isFirstTimeOpening = state.isFirstTimeOpening;
    }

    @Override
    public PersistenceConfig getPersistenceConfig() {
        return new PersistenceConfig(Project.FILE_PERSISTENCE_STORAGE);
    }
}
