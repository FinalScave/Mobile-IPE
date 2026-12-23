package com.qiplat.develop.framework.domain.page;

import android.app.Activity;

import com.rapid.api.Platform;
import com.rapid.api.component.page.code.DomainPage;
import com.rapid.api.component.page.code.DebugLogPage;
import com.rapid.api.framework.domain.page.OpenPlatformLogPageAction;

public class DefaultOpenPlatformLogPageAction implements OpenPlatformLogPageAction {
    @Override
    public void perform() {
        final Activity activity = Platform.getActivity();
        if (activity instanceof DomainPage) {
            ((DomainPage) activity).openToolPage(DebugLogPage.ID_DEBUG_LOG);
        }
    }
}
