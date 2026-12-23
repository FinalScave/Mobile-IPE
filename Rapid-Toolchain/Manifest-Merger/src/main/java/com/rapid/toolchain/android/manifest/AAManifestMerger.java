package com.rapid.toolchain.android.manifest;

import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.LogMessage;
import com.rapid.api.logging.Logger;
import com.rapid.api.logging.PrintListener;
import com.rapid.api.project.toolchain.android.manifest.ManifestMergeParams;
import com.rapid.api.project.toolchain.android.manifest.ManifestMerger;
import com.rapid.util.file.FileUtils;

import java.io.IOException;

public class AAManifestMerger implements ManifestMerger, Logger {
    private OnExecutionCallback callback;

    @Override
    public void merge(ManifestMergeParams params, OnExecutionCallback callback) {
        this.callback = callback;
        ManifestMerger2.Invoker<?> invoker = ManifestMerger2.newMerger(
                params.mainManifestFile,
                this,
                ManifestMerger2.MergeType.APPLICATION
        );
        invoker.setVerbose(false);
        invoker.withFeatures(ManifestMerger2.Invoker.Feature.AUTO_ADD_TOOLS_NAMESPACE);
        if (params.libraryManifestFiles != null) {
            invoker.addLibraryManifests(params.libraryManifestFiles);
        }
        if (params.placeholders != null) {
            invoker.setPlaceHolderValues(params.placeholders);
        }
        if (params.overridePackage != null) {
            invoker.setOverride(ManifestMerger2.SystemProperty.PACKAGE, params.overridePackage);
        }
        if (params.overrideVersionCode != null) {
            invoker.setOverride(ManifestMerger2.SystemProperty.VERSION_CODE, params.overrideVersionCode);
        }
        if (params.overrideVersionName != null) {
            invoker.setOverride(ManifestMerger2.SystemProperty.VERSION_NAME, params.overrideVersionName);
        }
        if (params.overrideMinSdk != null) {
            invoker.setOverride(ManifestMerger2.SystemProperty.MIN_SDK_VERSION, params.overrideMinSdk);
        }
        if (params.overrideTargetSdk != null) {
            invoker.setOverride(ManifestMerger2.SystemProperty.TARGET_SDK_VERSION, params.overrideTargetSdk);
        }
        if (params.mergedManifestFile == null) {
            callback.onPrintLine(LogLevel.ERROR, "Merged manifest file is null");
            return;
        }
        try {
            MergingReport report = invoker.merge();
            if (report.getResult().isError()) {
                report.log(this);
            }
            if (report.getMergedDocument().isPresent()) {
                FileUtils.writeFile(report.getMergedDocument().get().prettyPrint(), params.mergedManifestFile);
            }
        } catch (Exception e) {
            callback.onPrintLine(LogLevel.ERROR, e.getMessage());
        }
    }

    @Override
    public void info(String text) {
        if (callback != null) {
            callback.onPrintLine(LogLevel.INFO, text);
        }
    }

    @Override
    public void warning(String text) {
        if (callback != null) {
            callback.onPrintLine(LogLevel.WARNING, text);
        }
    }

    @Override
    public void error(String text) {
        if (callback != null) {
            callback.onPrintLine(LogLevel.ERROR, text);
        }
    }

    @Override
    public void log(LogMessage message) {
        if (message.getKind() == LogMessage.INFO || message.getKind() == LogMessage.DEBUG) {
            info(message.getInfo());
        } else if (message.getKind() == LogMessage.WARNING) {
            warning(message.getInfo());
        } else if (message.getKind() == LogMessage.ERROR) {
            error(message.getInfo());
        }
    }

    @Override
    public void diagnostic(Diagnostic<?> diagnostic) {

    }

    @Override
    public void trace(Throwable throwable) {

    }

    @Override
    public void setPrintListener(PrintListener listener) {

    }

    @Override
    public void clearAll() {

    }

    @Override
    public void close() throws IOException {

    }
}
