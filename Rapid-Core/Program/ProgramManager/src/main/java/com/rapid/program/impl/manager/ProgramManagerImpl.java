package com.rapid.program.impl.manager;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.framework.program.Program;
import com.rapid.framework.program.ProgramEngine;
import com.rapid.framework.program.ProgramInstaller;
import com.rapid.framework.program.ProgramManager;
import com.rapid.framework.program.ProgramValidator;
import com.rapid.framework.program.agent.ProgramAgent;
import com.rapid.framework.program.agent.ProgramAgentCenter;
import com.rapid.framework.program.android.event.PluginLifecycleCallable;
import com.rapid.framework.program.jvm.PluginWrapper;
import com.rapid.framework.program.model.ProgramModel;
import com.rapid.program.impl.util.ProgramInstallerImpl;
import com.rapid.program.impl.util.ProgramTopographer;
import com.rapid.framework.program.wrapper.ProgramWrapper;
import com.rapid.util.TypeUtils;
import com.rapid.util.file.FileUtils;
import com.rapid.util.function.Consumer;

import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * 全局微程序管理器，用于管理微程序
 *
 * @author Scave
 */
public final class ProgramManagerImpl implements ProgramManager {
    private static final String TAG = "ProgramManagerImpl";
    private static ProgramManagerImpl INSTANCE = new ProgramManagerImpl();
    private final ProgramAgentCenter agentCenter = new ProgramAgentCenterImpl();
    private final List<ProgramModel> programModels = new ArrayList<>();
    private final List<ProgramWrapper<?, ?, ?>> programWrappers = new ArrayList<>();

    private ProgramManagerImpl() {
    }

    public static ProgramManagerImpl getInstance() {
        return INSTANCE;
    }

    @Override
    public List<ProgramWrapper<?, ?, ?>> getProgramWrappers() {
        return this.programWrappers;
    }

    @Override
    public void addProgram(ProgramWrapper<?, ?, ?> programWrapper) {
        if (programWrappers.contains(programWrapper)) {
            return;
        }
        programModels.add(programWrapper.getModel());
        programWrappers.add(programWrapper);
    }

    public List<ProgramModel> scanProgramModels(File storageDir) {
        Log.i(TAG, "scan programs");
        if (!storageDir.exists() || !storageDir.isDirectory()) {
            return null;
        }
        File[] programDirs = storageDir.listFiles();
        if (programDirs == null) {
            return null;
        }
        List<ProgramModel> models = new ArrayList<>();
        for (File programDir : programDirs) {
            File propertyFile = new File(programDir, ProgramModel.FILE_PROPERTY);
            if (!propertyFile.exists()) {
                continue;
            }
            try {
                String text = FileUtils.readFile(propertyFile);
                JSONObject root = new JSONObject(text);
                String engineName = root.optString(ProgramModel.ENGINE, ProgramEngine.PLUGIN.name);
                ProgramEngine engine = ProgramEngine.from(engineName);
                ProgramAgent<?, ?, ?> activator = agentCenter.withEngine(engine);
                ProgramModel model = activator.createModel();
                model.readJSON(root);
                model.setProgramDir(programDir);
                models.add(model);
            } catch (Exception e) {
                Log.e(TAG, e.getMessage(), e);
            }
        }
        return models;
    }

    @Override
    public void scanProgramsFromDir(Context context, File storageDir, OnProgramScanListener listener) {
        List<ProgramModel> models = scanProgramModels(storageDir);
        if (models == null || models.isEmpty()) {
            return;
        }
        if (models.size() > 1) {
            ProgramTopographer topographer = new ProgramTopographer();
            models = topographer.topology(models);
        }
        for (ProgramModel model : models) {
            try {
                ProgramAgent<?, ?, ?> agent = agentCenter.withEngine(model.getEngine());
                ProgramWrapper<?, ?, ?> wrapper = agent.wrapProgram(this, TypeUtils.cast(model));
                addProgram(wrapper);
                listener.onScanSuccess(wrapper);
                Log.i(TAG, "Successfully scan program: " + model.getName());
            } catch (Exception e) {
                e.printStackTrace();
                listener.onScanFailure(e.getMessage());
            }
        }
    }

    @Override
    public void installProgram(Context context, String path, ProgramInstaller.InstallProgramCallback callback) {
        if (callback == null) {
            throw new IllegalArgumentException("InstallProgramCallback must not be null while importing plugin!");
        }
        ProgramInstaller installer = new ProgramInstallerImpl(this);
        installer.install(context, path, new InternalInstallCallback(callback));
    }

    @Override
    public void installProgram(Context context, Uri uri, ProgramInstaller.InstallProgramCallback callback) {
        if (callback == null) {
            throw new RuntimeException("InstallProgramCallback must not be null while importing plugin!");
        }
        ProgramInstaller installer = new ProgramInstallerImpl(this);
        installer.install(context, uri, new InternalInstallCallback(callback));
    }

    @Override
    public void uninstallProgram(ProgramWrapper<?, ?, ?> wrapper) {
        ProgramAgent<?, ?, ?> agent = agentCenter.withEngine(wrapper.getModel().getEngine());
        agent.doUninstall(TypeUtils.cast(wrapper));
        programWrappers.remove(wrapper);
        Log.i(TAG, "Successfully uninstall program: " + wrapper.getModel().getName());
    }

    @Override
    public void activateAllPrograms(OnProgramActivateListener listener) {
        List<ProgramWrapper<?, ?, ?>> loadFailedWrappers = new ArrayList<>();
        // 先init，让微程序预加载，在所有插件激活前做一些准备工作
        for (ProgramWrapper<?, ?, ?> wrapper : programWrappers) {
            if (!wrapper.isEnabled()) {
                continue;
            }
            try {
                ProgramAgent<?, ?, ?> agent = agentCenter.withEngine(wrapper.getModel().getEngine());
                agent.load(this, TypeUtils.cast(wrapper));
                Log.i(TAG, "Successfully load program: " + wrapper.getModel().getName());
            } catch (Throwable e) {
                e.printStackTrace();
                loadFailedWrappers.add(wrapper);
                listener.onActivateFailure(wrapper, e.getMessage());
            }
        }
        // 再进行统一激活
        for (ProgramWrapper<?, ?, ?> wrapper : programWrappers) {
            if (!wrapper.isEnabled() || loadFailedWrappers.contains(wrapper)) {
                continue;
            }
            ProgramAgent<?, ?, ?> agent = agentCenter.withEngine(wrapper.getModel().getEngine());
            try {
                agent.activate(TypeUtils.cast(wrapper));
                listener.onActivateSuccess(wrapper);
                Log.i(TAG, "Successfully activate program: " + wrapper.getModel().getName());
            } catch (Throwable e) {
                e.printStackTrace();
                listener.onActivateFailure(wrapper, e.getMessage());
            }
        }
    }

    @Override
    public void activateProgram(ProgramWrapper<?, ?, ?> wrapper) {
        ProgramAgent<?, ?, ?> agent = agentCenter.withEngine(wrapper.getModel().getEngine());
        try {
            agent.load(this, TypeUtils.cast(wrapper));
            agent.activate(TypeUtils.cast(wrapper));
        } catch (Throwable e) {
            e.printStackTrace();
        }
        Log.i(TAG, "Successfully activate program: " + wrapper.getModel().getName());
    }

    @Override
    public boolean deactivateProgram(ProgramWrapper<?, ?, ?> wrapper) {
        ProgramAgent<?, ?, ?> agent = agentCenter.withEngine(wrapper.getModel().getEngine());
        boolean success = agent.deactivate(TypeUtils.cast(wrapper));
        if (wrapper instanceof PluginWrapper) {
            PluginWrapper<?, ?> pluginWrapper = (PluginWrapper<?, ?>) wrapper;
            ClassLoader classLoader = pluginWrapper.getDescriptor().getClassLoader();
            ReduceManager.INSTANCE.reduceBy(classLoader);
        }
        Log.i(TAG, "Successfully deactivate program: " + wrapper.getModel().getName());
        return success;
    }

    @Override
    public void notifyPluginOnUiVisible() {
        for (ProgramWrapper<?, ?, ?> wrapper : programWrappers) {
            Program<?> program = wrapper.getProgram();
            if (program instanceof PluginLifecycleCallable) {
                ((PluginLifecycleCallable) program).onUiVisible();
            }
        }
    }

    @Override
    public void removeProgram(@NonNull String id) {
        Iterator<ProgramWrapper<?, ?, ?>> iterator = programWrappers.iterator();
        while (iterator.hasNext()) {
            ProgramWrapper<?, ?, ?> wrapper = iterator.next();
            if (id.equals(wrapper.getModel().getId())) {
                iterator.remove();
                break;
            }
        }
    }

    @Override
    public void forEachProgram(Consumer<ProgramWrapper<?, ?, ?>> consumer) {
        for (ProgramWrapper<?, ?, ?> wrapper : programWrappers) {
            consumer.accept(wrapper);
        }
    }

    @Override
    public boolean hasAnyProgram() {
        return programWrappers.size() > 0;
    }

    @Override
    public boolean hasProgram(String id) {
        return findProgram(id) != null;
    }

    @Override
    public ProgramWrapper<?, ?, ?> findProgramWrapper(String id) {
        if (id == null) {
            return null;
        }
        for (ProgramWrapper<?, ?, ?> wrapper : programWrappers) {
            if (wrapper.getModel().getId().equals(id)) {
                return wrapper;
            }
        }
        return null;
    }

    @Override
    public Program<?> findProgram(String id) {
        ProgramWrapper<?, ?, ?> wrapper = findProgramWrapper(id);
        if (wrapper != null) {
            return wrapper.getProgram();
        }
        return null;
    }

    @Override
    public void validateProgram(String programPath, ProgramValidator.OnProgramValidateListener listener) {

    }

    @SuppressWarnings("unchecked")
    public <M extends ProgramModel,
            P extends Program<?>,
            W extends ProgramWrapper<M, ?, P>> ProgramAgent<M, P, W> getAgent(ProgramEngine engine) {
        return (ProgramAgent<M, P, W>) agentCenter.withEngine(engine);
    }

    class InternalInstallCallback implements ProgramInstaller.InstallProgramCallback {
        private final ProgramInstaller.InstallProgramCallback delegate;

        public InternalInstallCallback(ProgramInstaller.InstallProgramCallback delegate) {
            this.delegate = delegate;
        }

        @Override
        public void onSuccess(@NonNull ProgramWrapper<?, ?, ?> wrapper, boolean needReboot) {
            if (!needReboot) {
                addProgram(wrapper);
            }
            try {
                ProgramAgent<?, ?, ?> agent = agentCenter.withEngine(wrapper.getModel().getEngine());
                agent.load(ProgramManagerImpl.this, TypeUtils.cast(wrapper));
                agent.doInstall(TypeUtils.cast(wrapper));
                delegate.onSuccess(wrapper, needReboot);
            } catch (Exception e) {
                delegate.onFailure(e.getMessage());
            }
        }

        @Override
        public void onFailure(@Nullable String msg) {
            delegate.onFailure(msg);
        }
    }
}
