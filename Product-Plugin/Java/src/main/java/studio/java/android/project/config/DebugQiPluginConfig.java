package studio.java.android.project.config;

import android.content.Intent;
import android.net.Uri;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.api.project.BaseProject;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.framework.program.model.ProgramModel;
import com.rapid.util.android.ContentUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.List;

import studio.java.android.project.AndroidProject;
import studio.java.android.project.task.build.GenerateQiPluginTask;

public class DebugQiPluginConfig extends AndroidRunConfig {
    public final static String ID = "android-debug-plugin";
    private final static String NAME = "调试书契插件";
    private final static String DEBUG_PLATFORM_NAME = "Tiecode";
    private final static String DEBUG_PLATFORM_APP_NAME = "结绳内测版";
    private final static String DEBUG_PLATFORM_APP_PKG = "com.tiecode.develop";
    private final static String DEBUG_PLATFORM_START_PAGE = "com.qiplat.develop.page.module.splash.Splash";
    private final static String ENTRY_PROGRAM_JSON = "META-INF/program.json";

    private AndroidProject project;
    private File pluginInstallDir;

    public DebugQiPluginConfig(AndroidProject rootProject) {
        super(rootProject);
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void prepare(ReadyPresentation presentation) {
        List<AndroidProject> appModules = getAppModules();
        if (appModules.size() == 1) {
            this.project = appModules.get(0);
            presentation.ready(true);
        } else {
            QiBottomListDialog dialog =  QiBottomListDialog.make(getActivity());
            dialog.setTitle("选择模块");
            dialog.setContentItems(appModules, BaseProject::getName, (parent, view, position, id) -> {
                this.project = appModules.get(position);
                presentation.ready(true);
                dialog.dismiss();
            });
        }
    }

    @Override
    public void run(ResultPresentation presentation) {
        if (!new File(project.getResourceDir(), ENTRY_PROGRAM_JSON).exists()) {
            getLogger().error("未在src/main/resources目录下找到" + ENTRY_PROGRAM_JSON);
            presentation.onFailure();
            return;
        }
        super.run(presentation);
    }

    @Override
    public void onResult(ExecutorResult result) {
        if (result == ExecutorResult.SUCCESS) {
            if (isDebugPlatformInstalled()) {
                GenerateQiPluginTask task =
                        (GenerateQiPluginTask) project.getTasks().getTask(GenerateQiPluginTask.ID);
                File pluginFile = task.getPluginOutputFile();
                getLogger().info("准备开始启动调试插件");
                startDebug(pluginFile);
            } else {
                getLogger().error("检测到未安装调试平台：" + DEBUG_PLATFORM_APP_NAME);
            }
        }
    }

    private void startDebug(File pluginFile) {
        File jsonFile = new File(project.getResourceDir(), ENTRY_PROGRAM_JSON);
        try {
            String text = FileUtils.readFile(jsonFile);
            JSONObject root = JSON.parseObject(text);
            String pluginId = root.getString(ProgramModel.ID);
            String programPath = getSystemPath().getPublicPath(PublicPath.PROGRAMS);
            this.pluginInstallDir = new File(
                    programPath.replace("Qiplat", DEBUG_PLATFORM_NAME),
                    pluginId
            );
        } catch (IOException e) {
            e.printStackTrace();
            getLogger().trace(e);
            return;
        }
        killRunningDebugPlatform();
        if (pluginInstallDir.exists()) {
            getLogger().info("检测到目标调试平台已安装该插件，将会覆盖旧插件启动调试");
            updateDebugPlatformPluginAndReboot(pluginFile);
        } else {
            getLogger().info("检测到目标调试平台未安装该插件，将进行首次安装");
            installPluginToDebugPlatform(pluginFile);
        }
    }

    private void updateDebugPlatformPluginAndReboot(File pluginFile) {
        //将插件copy到安装目录
        String filename = pluginFile.getName();
        try {
            FileUtils.copyFile(pluginFile, new File(pluginInstallDir, filename));
        } catch (IOException e) {
            e.printStackTrace();
            getLogger().trace(e);
            return;
        }
        //启动调试平台
        Intent intent = new Intent();
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setPackage(DEBUG_PLATFORM_APP_PKG);
        intent.setClassName(DEBUG_PLATFORM_APP_PKG, DEBUG_PLATFORM_START_PAGE);
        getActivity().startActivity(intent);
    }

    private void installPluginToDebugPlatform(File pluginFile) {
        Intent intent = new Intent();
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setPackage(DEBUG_PLATFORM_APP_PKG);
        intent.setClassName(DEBUG_PLATFORM_APP_PKG, DEBUG_PLATFORM_START_PAGE);
        intent.setData(Uri.fromFile(pluginFile));
        getActivity().startActivity(intent);
    }

    private void killRunningDebugPlatform() {
        Intent intent = new Intent();
        intent.setPackage(DEBUG_PLATFORM_APP_PKG);
        intent.setAction(IntentKeys.ACTION_SHUTDOWN);
        getApplicationContext().sendBroadcast(intent);
    }

    private boolean isDebugPlatformInstalled() {
        return ContentUtils.checkAppInstalled(getApplicationContext(), DEBUG_PLATFORM_APP_PKG);
    }

    @Override
    public ProjectVariant getVariant() {
        return ProjectVariant.RELEASE;
    }

    @Override
    public Project getProject() {
        return project;
    }

    @Override
    public String getTaskId() {
        return GenerateQiPluginTask.ID;
    }
}
