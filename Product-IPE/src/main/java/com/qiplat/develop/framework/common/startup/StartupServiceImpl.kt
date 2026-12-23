package com.qiplat.develop.framework.common.startup

import com.rapid.api.Platform
import com.rapid.api.framework.common.CommonActionKeys
import com.rapid.api.framework.common.setting.AppSettingKeys
import com.rapid.api.framework.common.startup.StartupService
import com.rapid.framework.service.AbstractService

class StartupServiceImpl : AbstractService(), StartupService {
    init {
        val framework = Platform.getFramework()
        framework.registerAction(CommonActionKeys.CHECK_NO_MEDIA, EnsureNoMediaActionImpl())
    }

    override fun isFirstStart(): Boolean {
        return Platform.getSharedPreferences().getBoolean(AppSettingKeys.APP_FIRST_START, true)
    }

    override fun isUserSchemaRead(): Boolean {
        return Platform.getSharedPreferences().getBoolean(AppSettingKeys.USER_SCHEME_READ, false)
    }

    override fun useStandaloneUI(): Boolean {
        return Platform.getSharedPreferences().getBoolean(AppSettingKeys.USE_STANDALONE_UI, false)
    }

    override fun ensureNoMediaFile() {
        Platform.getFramework().performAction0(CommonActionKeys.CHECK_NO_MEDIA)
    }
}