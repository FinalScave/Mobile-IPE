package com.qiplat.develop.framework.common.theme

import com.qiplat.open.ui.widget.dialog.QiNightModeDialog
import com.rapid.api.framework.common.theme.GotoDarkModeAction

class GotoDarkModeActionImpl : ChangeModeAction(), GotoDarkModeAction {
    override fun perform() {
        val activity = getAppCompatActivity()
        QiNightModeDialog()
            .show(activity.supportFragmentManager, "dialog")
            .dismissWith(1500) {
                startNew(activity)
            }
    }
}