package cn.tiecode.android.project.task.compile;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.util.file.FileUtils;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.config.DeployRunConfiguration;
import cn.tiecode.android.project.model.ConfigModel;
import cn.tiecode.compiler.TCContext;
import cn.tiecode.compiler.component.TCAndroidOptions;
import cn.tiecode.compiler.component.TCBuildProfile;
import cn.tiecode.compiler.component.TCOptions;
import cn.tiecode.compiler.component.TCTargetPlatform;
import cn.tiecode.compiler.platform.android.AndroidAppConfig;
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.compiler.util.TCJsonUtil;
import cn.tiecode.foundation.task.CompileWithTiecodecTask;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({})
public class AndroidCompileWithTiecodecTask extends CompileWithTiecodecTask<TiecodeAppProject> {
    private AndroidOutput output;

    public AndroidCompileWithTiecodecTask(ToolchainService tools) {
        super(tools);
    }

    public AndroidOutput getOutput() {
        return output;
    }

    @Override
    protected void buildOptions(TCOptions options) {
        //options.debugToolPath = getOutputPath();
        //options.debugPlatform = "com.tiecode.develop";
        options.platform = TCTargetPlatform.ANDROID;
        if (options.android == null) {
            options.android = new TCAndroidOptions();
        }
        ConfigModel config = project.configModel;
        AndroidAppConfig appConfig = new AndroidAppConfig();
        appConfig.appName = config.appName;
        appConfig.appIcon = config.iconPath;
        appConfig.minSdk = config.minSdk;
        appConfig.targetSdk = config.targetSdk;
        appConfig.versionCode = config.versionCode;
        appConfig.versionName = config.versionName;
        options.android.appConfig = appConfig;
        options.definitions = parseMacroDefinitions(config.macroDefinitions);
        if (DeployRunConfiguration.VARIANT_NAME.equals(variant.getName())) {
            options.profile = TCBuildProfile.DESIGNER;
        }
        /*String abi;
        if (variant.isDebug()) {
            abi = OSUtils.getSupportedABI();
        } else {
            abi = "all";
        }
        options.android.architecture = abi;*/
    }

    @Override
    protected void onCompileFinish(TCContext context) {
        project.clearSourceMapping();
        try {
            String json = FileUtils.readFile(getIntermediatePath("metadata.json"));
            output = TCJsonUtil.makeGson().fromJson(json, AndroidOutput.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Map<String, Object> parseMacroDefinitions(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        String[] lines = text.split("\\r?\\n");
        for (String line : lines) {
            String item = line.trim();
            if (item.isEmpty()) {
                continue;
            }
            int index = item.indexOf('=');
            if (index < 0) {
                result.put(item, null);
                continue;
            }
            String name = item.substring(0, index).trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("宏定义名称不能为空: " + item);
            }
            String value = item.substring(index + 1).trim();
            result.put(name, parseMacroValue(value));
        }
        return result.isEmpty() ? null : result;
    }

    private Object parseMacroValue(String value) {
        if ("真".equals(value)) {
            return true;
        }
        if ("假".equals(value)) {
            return false;
        }
        if (value.matches("-?\\d+")) {
            return Integer.parseInt(value);
        }
        if (value.matches("-?(\\d+\\.\\d*|\\d*\\.\\d+)([eE][+-]?\\d+)?")) {
            return Float.parseFloat(value);
        }
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
