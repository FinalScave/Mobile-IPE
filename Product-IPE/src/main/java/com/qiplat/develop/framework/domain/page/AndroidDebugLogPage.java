package com.qiplat.develop.framework.domain.page;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;

import com.qiplat.develop.R;
import com.rapid.android.ui.widget.log.HyperLinkedLogView;
import com.rapid.api.Platform;
import com.rapid.api.component.page.code.DebugLogPage;
import com.rapid.api.component.page.side.BaseToolPage;
import com.rapid.api.component.page.side.PageAnchor;
import com.rapid.api.component.page.side.ToolPageMenuRegistry;
import com.rapid.api.component.widget.log.LogView;
import com.rapid.api.ext.framework.BaseMenuAction;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.interaction.HyperLinkOpeningOption;
import com.rapid.api.framework.common.interaction.HyperLinkService;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.LogMessage;
import com.rapid.api.logging.Logger;
import com.rapid.api.logging.PrintListener;
import com.rapid.framework.data.DataHolder;

import java.util.List;

public class AndroidDebugLogPage extends BaseToolPage implements DebugLogPage, PrintListener {

    private HyperLinkedLogView logView;

    @Override
    public String getPageId() {
        return ID_DEBUG_LOG;
    }

    @Override
    public PageAnchor getAnchor() {
        return PageAnchor.BOTTOM;
    }

    @Override
    public ToolPageMenuRegistry getMenus() {
        return ToolPageMenuRegistry.fromActions(new ClearLogMenuAction());
    }

    @Override
    public String getName() {
        return context.getString(R.string.title_domain_bottom_debug_log);
    }

    @Override
    public View createView(Context context, ViewGroup container) {
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_domain_bottom_log, container, false);
        initOnClick(view);
        registerListenerForLogger();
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
    public void onPrintMessage(LogMessage message) {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        activity.runOnUiThread(() -> {
            logView.sendLog(message);
        });
    }

    @Override
    public void onPrintDiagnostic(Diagnostic<?> diagnostic) {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        activity.runOnUiThread(() -> {
            logView.sendLog(diagnostic);
        });
    }

    @Override
    public void onPrintTrace(Throwable throwable) {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        activity.runOnUiThread(() -> {
            logView.sendLog(throwable);
        });
    }

    @Override
    public void onClearAll() {
        getActivity().runOnUiThread(() -> {
            logView.clear();
        });
    }

    private void registerListenerForLogger() {
        Logger logger = Platform.getLogger();
        logger.setPrintListener(this);
    }

    private void unregisterListenerForLogger() {
        Platform.getLogger().setPrintListener(null);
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

    private static class ClearLogMenuAction extends BaseMenuAction<DataHolder> {
        @Override
        public String getId() {
            return "clearPlatformLog";
        }

        @Override
        public String getTitle() {
            return getApplicationContext().getString(R.string.title_domain_bottom_debug_log_clear);
        }

        @Override
        public Drawable getIcon() {
            return ContextCompat.getDrawable(getActivity(), R.drawable.ic_domain_toolpage_log_clear);
        }

        @Override
        public void perform(DataHolder arg) {
            getPlatformLogger().clearAll();
        }
    }
}