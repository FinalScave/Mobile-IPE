package studio.java.android.project.option;

import com.rapid.api.Platform;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.window.WindowService;
import com.rapid.api.project.structure.extension.PSObjectOpeningOption;
import com.rapid.api.project.structure.PSObject;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.framework.vfs.VirtualFile;

import java.io.File;

public class ProjectJSONOpeningOption implements PSObjectOpeningOption {
    private final static String CHANNEL_PLUGIN_JSON = "programJson";

    @Override
    public String getId() {
        return "editProjectJSON";
    }

    @Override
    public String getName() {
        return "在书契中编辑";
    }

    @Override
    public void open(PSObject object) {
        VirtualFile virtualFile = object.getVirtualFile();
        if (!(virtualFile instanceof LocalVirtualFile)) {
            return;
        }
        WindowService windowService = Platform.getService(DomainServiceKeys.WINDOW);
        File file = ((LocalVirtualFile) virtualFile).getPhysicalFile();
        if (file.getPath().endsWith("META-INF/program.json")) {
            windowService.openVirtualFile(virtualFile, CHANNEL_PLUGIN_JSON);
        } else {
            windowService.openVirtualFile(virtualFile);
        }
    }
}
