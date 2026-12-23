package com.qiplat.develop.framework.domain.page;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.qiplat.open.ui.widget.dialog.QiBottomListDialog;
import com.qiplat.develop.R;
import com.rapid.android.ui.widget.log.HyperLinkedLogView;
import com.rapid.api.Platform;
import com.rapid.api.component.page.code.BuildLogPage;
import com.rapid.api.component.page.side.BaseToolPage;
import com.rapid.api.component.page.side.PageAnchor;
import com.rapid.api.component.page.side.ToolPageMenuRegistry;
import com.rapid.api.component.widget.log.LogView;
import com.rapid.api.ext.framework.BaseMenuAction;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.interaction.HyperLinkOpeningOption;
import com.rapid.api.framework.common.interaction.HyperLinkService;
import com.rapid.api.logging.AndroidLogMessage;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.LogMessage;
import com.rapid.api.logging.Logger;
import com.rapid.api.logging.PrintListener;
import com.rapid.framework.data.DataHolder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicBoolean;

public class V1BuildLogPage extends BaseToolPage implements BuildLogPage, PrintListener {
    private static final int LOG_MESSAGE = 1;
    private static final int LOG_DIAGNOSTIC = 2;
    private static final int LOG_TRACE = 3;
    private static final int MAX_PENDING_LOGS = 300;
    private static final int MAX_LOGS_PER_FLUSH = 16;
    private static final long LOG_FLUSH_DELAY_MS = 250L;
    private static final int SEVERITY_DEBUG = 0;
    private static final int SEVERITY_INFO = 1;
    private static final int SEVERITY_WARNING = 2;
    private static final int SEVERITY_ERROR = 3;
    private static final int SEVERITY_ASSERT = 4;
    private static final int DEFAULT_MINIMUM_LOG_SEVERITY = SEVERITY_INFO;
    private static final String[] LOG_LEVEL_TITLES = {
            "全部",
            "Info 及以上",
            "Warning 及以上",
            "Error 及以上"
    };
    private static final int[] LOG_LEVEL_SEVERITIES = {
            SEVERITY_DEBUG,
            SEVERITY_INFO,
            SEVERITY_WARNING,
            SEVERITY_ERROR
    };

    private HyperLinkedLogView logView;
    private Logger logger;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Object pendingLogLock = new Object();
    private final Queue<PendingLog> pendingLogs = new ArrayDeque<>();
    private final AtomicBoolean flushScheduled = new AtomicBoolean(false);
    private final Runnable flushRunnable = this::flushPendingLogs;
    private volatile int minimumLogSeverity = DEFAULT_MINIMUM_LOG_SEVERITY;
    private int droppedLogCount;

    @Override
    public String getPageId() {
        return ID_BUILD_LOG;
    }

    @Override
    public PageAnchor getAnchor() {
        return PageAnchor.BOTTOM;
    }

    @Override
    public ToolPageMenuRegistry getMenus() {
        return ToolPageMenuRegistry.fromActions(new LogLevelMenuAction(this));
    }

    @Override
    public String getName() {
        return context.getString(R.string.title_domain_bottom_build_log);
    }

    @Override
    public View createView(Context context, ViewGroup container) {
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_domain_bottom_log, container, false);
        initOnClick(view);
        return view;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unregisterListenerForLogger();
    }

    @Override
    public LogView getLogView() {
        return logView;
    }

    @Override
    public void setLogger(Logger logger) {
        this.logger = logger;
        logger.setPrintListener(this);
    }

    @Override
    public void onPrintMessage(LogMessage message) {
        enqueueLog(LOG_MESSAGE, message);
    }

    @Override
    public void onPrintDiagnostic(Diagnostic<?> diagnostic) {
        enqueueLog(LOG_DIAGNOSTIC, diagnostic);
    }

    @Override
    public void onPrintTrace(Throwable throwable) {
        enqueueLog(LOG_TRACE, throwable);
    }

    @Override
    public void onClearAll() {
        clearPendingLogs();
        mainHandler.removeCallbacks(flushRunnable);
        flushScheduled.set(false);
        mainHandler.post(() -> {
            if (logView != null) {
                logView.clear();
            }
        });
    }

    private void enqueueLog(int type, Object payload) {
        if (logger == null) {
            return;
        }
        PendingLog pendingLog = new PendingLog(type, payload);
        if (!shouldDisplay(pendingLog)) {
            return;
        }
        synchronized (pendingLogLock) {
            if (pendingLogs.size() >= MAX_PENDING_LOGS) {
                if (pendingLog.isImportant() && dropQueuedLowPriorityLogLocked()) {
                    droppedLogCount++;
                } else {
                    droppedLogCount++;
                    scheduleFlush();
                    return;
                }
            }
            pendingLogs.offer(pendingLog);
        }
        scheduleFlush();
    }

    private void scheduleFlush() {
        if (flushScheduled.compareAndSet(false, true)) {
            mainHandler.postDelayed(flushRunnable, LOG_FLUSH_DELAY_MS);
        }
    }

    private void flushPendingLogs() {
        flushScheduled.set(false);
        if (logger == null || logView == null) {
            clearPendingLogs();
            return;
        }
        List<PendingLog> logs = drainPendingLogs();
        logView.beginBatchUpdate();
        try {
            for (PendingLog pendingLog : logs) {
                sendPendingLog(pendingLog);
            }
        } finally {
            logView.endBatchUpdate();
        }
        if (hasPendingLogs()) {
            scheduleFlush();
        }
    }

    private List<PendingLog> drainPendingLogs() {
        List<PendingLog> logs = new ArrayList<>(MAX_LOGS_PER_FLUSH + 1);
        synchronized (pendingLogLock) {
            if (droppedLogCount > 0) {
                logs.add(new PendingLog(LOG_MESSAGE, createDroppedLogMessage(droppedLogCount)));
                droppedLogCount = 0;
            }
            while (logs.size() < MAX_LOGS_PER_FLUSH && !pendingLogs.isEmpty()) {
                logs.add(pendingLogs.poll());
            }
        }
        return logs;
    }

    private boolean hasPendingLogs() {
        synchronized (pendingLogLock) {
            return droppedLogCount > 0 || !pendingLogs.isEmpty();
        }
    }

    private boolean dropQueuedLowPriorityLogLocked() {
        Iterator<PendingLog> iterator = pendingLogs.iterator();
        while (iterator.hasNext()) {
            PendingLog pendingLog = iterator.next();
            if (!pendingLog.isImportant()) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    private void clearPendingLogs() {
        synchronized (pendingLogLock) {
            pendingLogs.clear();
            droppedLogCount = 0;
        }
    }

    private LogMessage createDroppedLogMessage(int count) {
        return new AndroidLogMessage(
                "Skipped " + count + " build log entries to keep UI responsive.",
                LogMessage.WARNING
        );
    }

    private boolean shouldDisplay(PendingLog pendingLog) {
        return pendingLog.getSeverity() >= minimumLogSeverity;
    }

    private void showLogLevelSelector() {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        QiBottomListDialog dialog = QiBottomListDialog.make(activity);
        dialog.setTitle("日志等级");
        dialog.setContentItems(getLogLevelDisplayTitles(), (AdapterView.OnItemClickListener) (parent, view, position, id) -> {
            setMinimumLogSeverity(LOG_LEVEL_SEVERITIES[position]);
            dialog.dismiss();
        });
    }

    private String[] getLogLevelDisplayTitles() {
        String[] titles = LOG_LEVEL_TITLES.clone();
        int index = getCurrentLogLevelIndex();
        if (index >= 0 && index < titles.length) {
            titles[index] = titles[index] + "（当前）";
        }
        return titles;
    }

    private int getCurrentLogLevelIndex() {
        for (int i = 0; i < LOG_LEVEL_SEVERITIES.length; i++) {
            if (LOG_LEVEL_SEVERITIES[i] == minimumLogSeverity) {
                return i;
            }
        }
        return 1;
    }

    private void setMinimumLogSeverity(int minimumLogSeverity) {
        this.minimumLogSeverity = minimumLogSeverity;
        clearPendingLogs();
        mainHandler.removeCallbacks(flushRunnable);
        flushScheduled.set(false);
    }

    private void sendPendingLog(PendingLog pendingLog) {
        if (pendingLog.type == LOG_MESSAGE) {
            logView.sendLog((LogMessage) pendingLog.payload);
        } else if (pendingLog.type == LOG_DIAGNOSTIC) {
            logView.sendLog((Diagnostic<?>) pendingLog.payload);
        } else if (pendingLog.type == LOG_TRACE) {
            logView.sendLog((Throwable) pendingLog.payload);
        }
    }

    private void unregisterListenerForLogger() {
        if (logger != null) {
            logger.setPrintListener(null);
        }
        this.logger = null;
        clearPendingLogs();
        mainHandler.removeCallbacks(flushRunnable);
        flushScheduled.set(false);
    }

    private void initOnClick(View view) {
        logView = view.findViewById(R.id.fragment_code_right_logcatview);
        logView.setOnHyperLinkClickListener(link -> {
            HyperLinkService hyperLinkProvider = Platform.getService(CommonServiceKeys.HYPER_LINK);
            List<HyperLinkOpeningOption> openingOptions = hyperLinkProvider.getOpeningOptions(link);
            if (openingOptions.isEmpty()) {
                return;
            }
            openingOptions.get(0).open(link);
        });
    }

    private static int getLogMessageSeverity(LogMessage message) {
        switch (message.getKind()) {
            case LogMessage.DEBUG:
                return SEVERITY_DEBUG;
            case LogMessage.WARNING:
                return SEVERITY_WARNING;
            case LogMessage.ERROR:
                return SEVERITY_ERROR;
            case LogMessage.ASSERT:
                return SEVERITY_ASSERT;
            case LogMessage.INFO:
            default:
                return SEVERITY_INFO;
        }
    }

    private static int getDiagnosticSeverity(Diagnostic<?> diagnostic) {
        switch (diagnostic.getKind()) {
            case Diagnostic.KIND_ERROR:
                return SEVERITY_ERROR;
            case Diagnostic.KIND_WARNING:
            case Diagnostic.KIND_MANDATORY_WARNING:
                return SEVERITY_WARNING;
            case Diagnostic.KIND_NOTE:
            case Diagnostic.KIND_OTHER:
            default:
                return SEVERITY_INFO;
        }
    }

    private static class LogLevelMenuAction extends BaseMenuAction<DataHolder> {
        private final V1BuildLogPage page;

        LogLevelMenuAction(V1BuildLogPage page) {
            this.page = page;
        }

        @Override
        public String getId() {
            return "buildLogLevel";
        }

        @Override
        public String getTitle() {
            return "日志等级";
        }

        @Override
        public Drawable getIcon() {
            return null;
        }

        @Override
        public void perform(DataHolder arg) {
            page.showLogLevelSelector();
        }
    }

    private static class PendingLog {
        final int type;
        final Object payload;

        PendingLog(int type, Object payload) {
            this.type = type;
            this.payload = payload;
        }

        boolean isImportant() {
            return getSeverity() >= SEVERITY_WARNING;
        }

        int getSeverity() {
            if (type == LOG_MESSAGE && payload instanceof LogMessage) {
                return getLogMessageSeverity((LogMessage) payload);
            }
            if (type == LOG_DIAGNOSTIC && payload instanceof Diagnostic) {
                return getDiagnosticSeverity((Diagnostic<?>) payload);
            }
            if (type == LOG_TRACE) {
                return SEVERITY_ERROR;
            }
            return SEVERITY_INFO;
        }
    }
}
