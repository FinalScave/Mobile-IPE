package com.rapid.api.component.widget.log;

import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.LogMessage;
import com.rapid.framework.data.link.HyperLink;

public interface LogView {
    void sendLog(LogMessage message);

    void sendLog(Diagnostic<?> diagnostic);

    void sendLog(Throwable throwable);

    void setOnHyperLinkClickListener(OnHyperLinkClickListener listener);

    void clear();

    interface OnHyperLinkClickListener {
        void onHyperLinkClick(HyperLink link);
    }
}
