package cn.tiecode.foundation.project;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.DefaultOpeningOption;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.Project;
import com.rapid.api.project.CodeProjectManager;
import com.rapid.framework.data.notification.Banner;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.util.android.ContextUtils;
import com.rapid.util.zip.ZipUtils;
import com.tiecode.setting.TiecodeSettingsBuilder;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

import cn.tiecode.R;
import cn.tiecode.api.TiecodeApiKeys;
import cn.tiecode.api.tool.TiecodeSdk;
import cn.tiecode.foundation.lang.tie.TiecodeLanguage;
import cn.tiecode.foundation.lang.tie.TiecodeLanguageFactory;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageEngine;
import cn.tiecode.foundation.lang.tie.operator.TiecodeOperatorProvider;
import cn.tiecode.foundation.lang.tly.TLYLanguage;
import cn.tiecode.foundation.lang.tly.TLYLanguageFactory;
import cn.tiecode.foundation.lang.tly.engine.TLYLanguageEngine;
import cn.tiecode.foundation.menu.editor.action.EditLayoutAction;
import cn.tiecode.foundation.project.file.ClassFileCreationOption;
import cn.tiecode.foundation.project.file.ProjectFileFilter;
import cn.tiecode.foundation.project.file.TiecodeLibInProjectDirFilter;
import cn.tiecode.foundation.project.file.TiecodeProjectFileManager;
import cn.tiecode.foundation.project.file.UnitExpansionCase;
import cn.tiecode.foundation.util.ContextLocal;
import cn.tiecode.foundation.util.FileSuffixesExt;

public abstract class TiecodeProjectManager<T extends TiecodeProject> extends CodeProjectManager<T> {

    public TiecodeProjectManager() {
        this.fileManager = new TiecodeProjectFileManager<>();
        fileManager.enableProjectJSONFilter();
        fileManager.addPSObjectFilter(new ProjectFileFilter());
        fileManager.addPSObjectFilter(new TiecodeLibInProjectDirFilter());
        fileManager.addPSObjectOpeningOption(
                DefaultOpeningOption.INSTANCE, "t", "java", "c", "cpp", "cxx", "h", "hpp");
        fileManager.addPSObjectCreationOption(new ClassFileCreationOption());
        fileManager.addPSObjectExpansionCase(new UnitExpansionCase(), "t");
        languageManager.registerLanguageFactory(new TiecodeLanguageFactory());
        languageManager.registerLanguageFactory(new TLYLanguageFactory());
        languageManager.registerOperatorProvider(TiecodeLanguage.ID, new TiecodeOperatorProvider());
        TiecodeLanguageEngine tiecodeLanguageEngine = new TiecodeLanguageEngine();
        languageManager.registerEngine(TiecodeLanguage.ID, tiecodeLanguageEngine);
        languageManager.registerEngine(TLYLanguage.ID, new TLYLanguageEngine(tiecodeLanguageEngine));
        if (Platform.getSharedPreferences().getBoolean(TiecodeSettingsBuilder.KEY_CODEDIAGNOSIS, true)) {
            tiecodeLanguageEngine.setRealTimeLint(true);
        }
    }

    @Override
    public void load(T project, LoadingPresentation presentation) {
        //检查工具链
        Banner banner = new Banner(
                "initToolchain",
                "初始化工具链...",
                true
        );
        presentation.showBanner(NotificationLevel.INFO, banner);
        TiecodeSdk tiecodeSdk = getTiecodeSdk();
        if (!tiecodeSdk.isInstalled(Platform.getApplicationContext())) {
            try {
                tiecodeSdk.install(Platform.getApplicationContext());
            } catch (IOException e) {
                presentation.onFailure(e);
            }
        }
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    @Override
    public String backup(T project) {
        String backupDirPath = Platform.getSystemPath().getPublicPath(PublicPath.BACKUPS);
        File backupDir = new File(backupDirPath);
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }
        File projectDir = project.getProjectDir();
        if (!projectDir.exists()) {
            return null;
        }
        File[] files = projectDir.listFiles();
        if (files == null) {
            return null;
        }
        try {
            File cacheDir = project.getChildFile(Project.DIR_CACHE);
            File buildDir = project.getChildFile(Project.DIR_BUILD);
            File baseLibDir = project.getBaseLibDir();
            Collection<File> backupFiles = new ArrayList<>();
            for (File file : files) {
                if (file.equals(cacheDir) || file.equals(buildDir)) {
                    continue;
                }
                backupFiles.add(file);
            }
            String path = backupDirPath + File.separator + project.getName() + FileSuffixesExt.SOURCE_PACKAGE;
            ZipUtils.zipFiles(backupFiles, path, file -> file.equals(baseLibDir));
            return path;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    protected void checkInitProject(T project) throws JSONException, IOException {
        // 检测名称(旧版本类库更名为绳包)
        File oldLibDir = new File(project.getProjectDir(), "类库");
        if (oldLibDir.exists()) {
            File newLibDir = new File(project.getProjectDir(), TieLibKeys.PROJECT_LIB_DIR);
            oldLibDir.renameTo(newLibDir);
        }
        // 检查基本库更新
        getTiecodeSdk().checkProjectBaseLib(project);
    }

    protected TiecodeSdk getTiecodeSdk() {
        ToolchainService service = Platform.getService(ProjectServiceKeys.TOOLCHAIN);
        return service.getTool(TiecodeApiKeys.TIECODE_SDK);
    }

    protected Drawable getTypeIcon() {
        Context context = ContextLocal.currentContext();
        return ContextUtils.getDrawable(context, R.drawable.ic_project_identifier);
    }
}
