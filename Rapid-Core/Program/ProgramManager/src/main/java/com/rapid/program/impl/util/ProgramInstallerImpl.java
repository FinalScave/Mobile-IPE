package com.rapid.program.impl.util;

import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.framework.BackgroundTask;
import com.rapid.framework.program.ProgramEngine;
import com.rapid.framework.program.ProgramInstaller;
import com.rapid.framework.program.android.DvmPluginWrapper;
import com.rapid.framework.program.js.JSModel;
import com.rapid.framework.program.js.JSProgram;
import com.rapid.framework.program.util.ProgramVersion;
import com.rapid.program.impl.android.activation.PluginAgent;
import com.rapid.program.impl.android.util.PluginLibExtractor;
import com.rapid.program.impl.android.wrapper.AndroidPluginWrapper;
import com.rapid.framework.program.jvm.PluginWrapper;
import com.rapid.framework.program.jvm.model.PluginModel;
import com.rapid.framework.program.model.ProgramModel;
import com.rapid.framework.program.wrapper.ProgramWrapper;
import com.rapid.program.impl.js.JSProgramWrapper;
import com.rapid.program.impl.manager.ProgramManagerImpl;
import com.rapid.util.TypeUtils;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.android.EnvUtils;
import com.rapid.util.file.FileUtils;
import com.rapid.util.android.SAFUtils;
import com.rapid.util.file.StreamUtils;
import com.rapid.util.zip.ZipUtils;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ProgramInstallerImpl implements ProgramInstaller {
    private ProgramManagerImpl programManager;
    private String installingDir;

    public ProgramInstallerImpl(ProgramManagerImpl programManager) {
        this.programManager = programManager;
        this.installingDir = Platform.getSystemPath().getPublicPath(PublicPath.PROGRAMS);
    }

    public ProgramInstallerImpl(ProgramManagerImpl programManager, String installingDir) {
        this.programManager = programManager;
        this.installingDir = installingDir;
    }

    @Override
    public void install(Context context, String path, InstallProgramCallback callback) {
        installAsync(context, new ProgramReader() {
            @Override
            public InputStream readInput() throws IOException {
                return SAFUtils.getInputForPath(context, path);
            }

            @Override
            public String getName() {
                return FileUtils.getFileName(path);
            }
        }, callback);
    }

    @Override
    public void install(Context context, Uri uri, InstallProgramCallback callback) {
        installAsync(context, new ProgramReader() {
            @Override
            public InputStream readInput() throws IOException {
                return context.getContentResolver().openInputStream(uri);
            }

            @Override
            public String getName() {
                return FileUtils.getFileName(uri.getPath());
            }
        }, callback);
    }

    @Override
    public void installFromAsset(Context context, String path, InstallProgramCallback callback) {
        installSync(context, new ProgramReader() {
            @Override
            public InputStream readInput() throws IOException {
                return context.getAssets().open(path);
            }

            @Override
            public String getName() {
                return FileUtils.getFileName(path);
            }
        }, callback);
    }

    private void installAsync(Context context, ProgramReader reader, InstallProgramCallback callback) {
        BackgroundTask.getInstance().execute(() -> {
            installSync(context, reader, callback);
        });
    }

    private void installSync(Context context, ProgramReader reader, InstallProgramCallback callback) {
        File programDir = null;
        try {
            //如果读不到文件直接失败
            InputStream programIn = reader.readInput();
            if (programIn == null) {
                callback.onFailure("Invalid program file!");
                return;
            }
            String programName = reader.getName();
            if (programName == null) {
                programName = System.currentTimeMillis() + FileSuffixes.PROGRAM_PACKAGE;
            }
            //将读进来的文件复制到临时目录
            String cachePath = Platform.getSystemPath().getPrivatePath("cache") + File.separator + "Program";
            File tmpFile = new File(cachePath, programName);
            FileUtils.copyFile(programIn, tmpFile, true);
            ZipFile zipFile = new ZipFile(tmpFile);
            //如果找不到META-INF/program.json，则直接失败
            ZipEntry entry = zipFile.getEntry(PluginModel.ENTRY_META);
            if (entry == null) {
                callback.onFailure("Invalid program file");
                return;
            }
            //读取微程序模型信息
            InputStream stream = zipFile.getInputStream(entry);
            String text = StreamUtils.readStream(stream);
            JSONObject root = new JSONObject(text);
            String engineName = root.optString(ProgramModel.ENGINE, ProgramEngine.PLUGIN.name);
            ProgramEngine engine = ProgramEngine.from(engineName);
            ProgramModel model = createModelByEngine(engine);
            model.readJSON(root);
            String unsupportedMessage = ProgramVersion.getUnsupportedMessage(model.getMinSupport());
            if (unsupportedMessage != null) {
                callback.onFailure(unsupportedMessage);
                return;
            }
            //开始安装
            boolean needReboot = false;
            if (TextUtils.isEmpty(model.getId())) {
                callback.onFailure("Invalid program id(program id cannot be empty)");
                return;
            }
            programDir = new File(installingDir, model.getId());
            if (programDir.exists()) {
                needReboot = true;
                FileUtils.deleteChildren(programDir);
                programManager.removeProgram(model.getId());
            } else {
                programDir.mkdirs();
            }
            model.setProgramDir(programDir);
            ProgramWrapper<?, ?, ?> wrapper = installProgramInternal(context, model, root, tmpFile);
            callback.onSuccess(wrapper, needReboot);
        } catch (Exception e) {
            e.printStackTrace();
            callback.onFailure(e.getMessage());
            if (programDir != null) {
                FileUtils.delete(programDir);
            }
        } finally {
            programManager = null;
        }
    }

    private ProgramModel createModelByEngine(ProgramEngine engine) {
        ProgramModel model;
        switch (engine) {
            case JS:
                model = new JSModel();
                break;
            default:
                model = new PluginModel();
                break;
        }
        return model;
    }

    private ProgramWrapper<?, ?, ?> installProgramInternal(
            Context context, ProgramModel model, JSONObject root, File pluginFile) throws Exception {
        switch (model.getEngine()) {
            case JS:
                return installJsPlugin(context, (JSModel) model, root, pluginFile);
            case LUA:
                throw new RuntimeException("Unsupported program");
            default:
                return installAndroidPlugin(context, (PluginModel) model, root, pluginFile);
        }
    }

    private ProgramWrapper<?, ?, ?> installJsPlugin(
            Context context, JSModel model, JSONObject root, File pluginFile) throws Exception {
        //解压JS脚本到插件目录
        String installingPath = model.getProgramDir().getPath();
        ZipUtils.unzipFile(pluginFile.getPath(), installingPath);
        // program.json 拷贝到插件根目录
        FileUtils.copyFile(installingPath + File.separator + ProgramModel.ENTRY_META, installingPath + File.separator + ProgramModel.FILE_PROPERTY);
        //创建Wrapper
        JSProgramWrapper wrapper = programManager.<JSModel, JSProgram, JSProgramWrapper>getAgent(ProgramEngine.JS).wrapProgram(programManager, model);
        return wrapper;
    }

    private ProgramWrapper<?, ?, ?> installAndroidPlugin(
            Context context, PluginModel model, JSONObject root, File pluginFile) throws Exception {
        //将apk复制到插件目录
        String apkName = pluginFile.getName();
        File destFile = new File(model.getProgramDir(), apkName);
        FileUtils.copyFile(pluginFile, destFile);
        //写出apkName到配置json文件
        File propertyFile = new File(model.getProgramDir(), PluginModel.FILE_PROPERTY);
        root.put(PluginModel.FILE_NAME, apkName);
        FileUtils.writeFile(root.toString(), propertyFile);
        //导出lib
        File libDir = EnvUtils.getPluginLibDir(context, model.getId());
        PluginLibExtractor.extractNativeLib(destFile, libDir);
        model.setFileName(apkName);

        //在Android14以后，DexClassLoader不再支持从可写文件加载 dex/jar 文件
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            destFile.setReadOnly();
        }

        //创建Wrapper
        return programManager.getAgent(ProgramEngine.PLUGIN).wrapProgram(programManager, model);
    }

    private interface ProgramReader {
        InputStream readInput() throws IOException;

        String getName();
    }
}
