package com.rapid.toolchain.android.manifest;

import androidx.annotation.NonNull;

import com.rapid.api.logging.AndroidLogMessage;
import com.rapid.api.logging.LogMessage;
import com.rapid.api.logging.Logger;
import com.rapid.toolchain.android.manifest.model.FileAndLine;

/**
 * Helper to create {@link IMergerLog} instances with specific purposes
 */
public abstract class MergerLog {

    /**
     * Create a new instance of a {@link MergerLog} that prints to an {@link Logger}
     *
     * @param sdkLog a non-null {@link Logger}
     * @return A new IMergeLog
     */
    public static IMergerLog wrapSdkLog(@NonNull final Logger sdkLog) {
        return new IMergerLog() {
            @Override
            public void error(@NonNull Severity severity, @NonNull FileAndLine location, @NonNull String message, Object... msgParams) {
                switch (severity) {
                    case INFO:
                        sdkLog.log(new AndroidLogMessage(
                                message,
                                LogMessage.DEBUG
                        ));
                        break;
                    case WARNING:
                        sdkLog.log(new AndroidLogMessage(
                                "Warning: " + message + ' ' + location,
                                LogMessage.WARNING
                        ));
                        break;
                    case ERROR:
                        sdkLog.log(new AndroidLogMessage(
                                "Error: " + message + ' ' + location,
                                LogMessage.ERROR
                        ));
                }
            }

            @Override
            public void conflict(@NonNull Severity severity, @NonNull FileAndLine location1, @NonNull FileAndLine location2, @NonNull String message, Object... msgParams) {
              //  switch (severity) {
                //    case ERROR:
                sdkLog.log(new AndroidLogMessage(
                        String.format(message, msgParams) + "\nlocation 1: " + location1 + "\n location 2: " + location2,
                        LogMessage.ERROR
                ));
                //}
            }
        };
    }
}
