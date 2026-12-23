package com.qiplat.develop.framework.domain.page;

import android.app.Activity;

import com.rapid.api.Platform;
import com.rapid.api.component.page.code.BuildLogPage;
import com.rapid.api.component.page.code.DomainPage;
import com.rapid.api.framework.domain.page.OpenBuildLogPageAction;

public class DefaultOpenBuildLogPageAction implements OpenBuildLogPageAction {
    @Override
    public void perform() {
        final Activity activity = Platform.getActivity();
        if (activity instanceof DomainPage) {
            ((DomainPage) activity).openToolPage(BuildLogPage.ID_BUILD_LOG);
        }
    }
}
