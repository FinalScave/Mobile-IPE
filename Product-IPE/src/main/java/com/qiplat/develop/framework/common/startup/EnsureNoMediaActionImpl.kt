package com.qiplat.develop.framework.common.startup

import com.rapid.api.ext.framework.BaseAction
import com.rapid.api.framework.common.startup.EnsureNoMediaAction
import java.io.File
import java.io.IOException

class EnsureNoMediaActionImpl : BaseAction(), EnsureNoMediaAction {
    override fun perform() {
        val file = File(systemPath.publicRootPath, ".nomedia")
        if (!file.exists()) {
            try {
                file.createNewFile()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

}