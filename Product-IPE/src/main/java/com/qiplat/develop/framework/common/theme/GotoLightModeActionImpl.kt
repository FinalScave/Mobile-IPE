package com.qiplat.develop.framework.common.theme

import com.qiplat.open.ui.widget.dialog.QiDayModeDialog
import com.rapid.api.framework.common.theme.GotoLightModeAction

class GotoLightModeActionImpl : ChangeModeAction(),
    GotoLightModeAction {

    override fun perform() {
        val activity = getAppCompatActivity()
        QiDayModeDialog()
            .show(activity.supportFragmentManager, "dialog")
            .dismissWith(1500) {
                startNew(activity)
            }
    }

}