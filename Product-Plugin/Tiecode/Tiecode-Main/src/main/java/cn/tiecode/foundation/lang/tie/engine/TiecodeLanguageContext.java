package cn.tiecode.foundation.lang.tie.engine;

import com.rapid.api.Platform;
import com.rapid.api.lang.engine.DefaultLanguageContext;
import com.rapid.api.lang.engine.baseModel.TextChange;
import com.rapid.api.project.Project;
import com.rapid.framework.vfs.VirtualFile;
import com.tiecode.setting.TiecodeSettingsBuilder;

import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import cn.tiecode.compiler.TCContext;
import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.component.TCOptions;
import cn.tiecode.compiler.foundation.TCLogLevel;
import cn.tiecode.compiler.ide.TCTextChange;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.project.TiecodeProject;

public class TiecodeLanguageContext extends DefaultLanguageContext {
    private static class Holder {
        final static TiecodeLanguageContext INSTANCE = new TiecodeLanguageContext();
    }

    public static TiecodeLanguageContext getInstance() {
        return Holder.INSTANCE;
    }

    private TiecodeLanguageContext() {
    }

    private final Map<Project, TCIDEService> ideServiceMap = new ConcurrentHashMap<>();
    private volatile TCIDEService ideService;

    @Override
    public void dipOpenProject(Project project) {
        if (!(project instanceof TiecodeProject)) {
            return;
        }

        TCIDEService oldService = ideServiceMap.remove(project);
        if (oldService != null) {
            oldService.cancel();
        }

        TiecodeProject tiecodeProject = (TiecodeProject) project;

        String namespace = tiecodeProject.getNamespace();
        TCOptions options = new TCOptions();
        options.debug = true;
        options.ideMode = true;
        options.logLevel = getCompilerLogLevel();
        options.sourceVersion = tiecodeProject.getSourceVersion();
        options.packageName = namespace;
        options.platform = tiecodeProject.getPlatform();
        TCContext context = new TCContext(options);
        TCIDEService newService = new TCIDEService(context);

        ideService = newService;
        ideServiceMap.put(project, newService);

        reload(project);
    }

    private static TCLogLevel getCompilerLogLevel() {
        return Platform.getSharedPreferences().getBoolean(TiecodeSettingsBuilder.KEY_YELLOWERROR, true)
                ? TCLogLevel.WARNING
                : TCLogLevel.ERROR;
    }

    @Override
    public void didCloseProject(Project project) {
        TCIDEService service = ideServiceMap.remove(project);
        if (service != null) {
            service.cancel();
        }
        if (ideService == service) {
            if (ideServiceMap.isEmpty()) {
                ideService = null;
            } else {
                ideService = ideServiceMap.values().iterator().next();
            }
        }
    }

    @Override
    public void didChangeDocumentContent(VirtualFile virtualFile, String newText) {
        super.didChangeDocumentContent(virtualFile, newText);
        if (!isTieSource(virtualFile)) {
            return;
        }
        TCIDEService service = getIDEService();
        if (service == null) {
            return;
        }
        try {
            service.didChangeSource(virtualFile.asURI(), newText);
        } catch (Throwable ignore) {
        }
    }

    @Override
    public void didChangeDocumentContent(VirtualFile virtualFile, TextChange textChange) {
        if (!isTieSource(virtualFile)) {
            return;
        }
        TCIDEService service = getIDEService();
        if (service == null) {
            return;
        }
        try {
            TCTextChange tcTextChange = TCConvertUtil.convertAsTCTextChange(textChange);
            if (tcTextChange != null) {
                service.didChangeSourceIncremental(virtualFile.asURI(), tcTextChange);
            }
        } catch (Throwable ignore) {
        }
    }

    @Override
    public void didCreateWorkspaceFile(VirtualFile virtualFile) {
        super.didCreateWorkspaceFile(virtualFile);
        if (!isTieSource(virtualFile)) {
            return;
        }
        TCIDEService service = getIDEService();
        if (service == null) {
            return;
        }
        try {
            service.didCreateSource(virtualFile.asURI(), getDynamicContent(virtualFile));
        } catch (Throwable ignore) {
        }
    }

    @Override
    public void didDeleteWorkspaceFile(VirtualFile virtualFile) {
        boolean tieSource = isTieSource(virtualFile);
        TCIDEService service = getIDEService();
        super.didDeleteWorkspaceFile(virtualFile);
        if (!tieSource || service == null) {
            return;
        }
        try {
            service.didDeleteSource(virtualFile.asURI());
        } catch (Throwable ignore) {
        }
    }

    @Override
    public void didRenameWorkspaceFile(VirtualFile oldVirtualFile, VirtualFile newVirtualFile) {
        boolean oldIsTieSource = isTieSource(oldVirtualFile);
        boolean newIsTieSource = isTieSource(newVirtualFile);
        super.didRenameWorkspaceFile(oldVirtualFile, newVirtualFile);
        TCIDEService service = getIDEService();
        if (service == null) {
            return;
        }
        try {
            if (oldIsTieSource && newIsTieSource) {
                service.didRenameSource(oldVirtualFile.asURI(), newVirtualFile.asURI());
            } else if (oldIsTieSource) {
                service.didDeleteSource(oldVirtualFile.asURI());
            } else if (newIsTieSource) {
                service.didCreateSource(newVirtualFile.asURI(), getDynamicContent(newVirtualFile));
            }
        } catch (Throwable ignore) {
        }
    }

    public void reload(Project project) {
        if (!(project instanceof TiecodeProject)) {
            return;
        }
        if (ideService == null) {
            return;
        }
        TiecodeProject tiecodeProject = (TiecodeProject) project;
        fileContentMap.clear();
        List<File> sourceFiles = tiecodeProject.scanCompileSources();
        addFiles(sourceFiles);
        ideService.compileFiles(sourceFiles);
    }

    public TCIDEService getIDEService() {
        return ideService;
    }

    private boolean isTieSource(VirtualFile virtualFile) {
        if (virtualFile == null || !virtualFile.isFile()) {
            return false;
        }
        String extension = virtualFile.getExtension();
        return extension != null && "t".equals(extension.toLowerCase(Locale.ROOT));
    }
}
