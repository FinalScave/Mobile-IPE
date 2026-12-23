package com.qiplat.develop.framework;

import com.qiplat.develop.framework.common.activity.ExitAppAction;
import com.qiplat.develop.framework.common.startup.CheckUpdateAction;
import com.qiplat.develop.framework.common.startup.CheckUserLicenseAction;
import com.rapid.framework.data.Key;

public interface InternalActionKeys {
    Key<ExitAppAction> EXIT_APP = new Key<>(ExitAppAction.class);
    Key<CheckUpdateAction> CHECK_UPDATE = new Key<>(CheckUpdateAction.class);
    Key<CheckUserLicenseAction> CHECK_USER_LICENSE = new Key<>(CheckUserLicenseAction.class);
}
