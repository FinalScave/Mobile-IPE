package com.qiplat.develop.framework.common.quick

import android.content.Intent
import com.qiplat.develop.page.module.file.FileSelect
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.component.page.AnimActionablePage
import com.rapid.api.framework.common.intent.IntentKeys
import com.rapid.api.framework.common.quick.OpenFileSelectorAction2

class OpenFileSelectorAction2Impl : BaseObject(), OpenFileSelectorAction2 {

    override fun perform(arg1: Int, arg2: Array<out String>?, arg3: Int) {
        val activity = getAppCompatActivity()
        val intent = Intent(activity, FileSelect::class.java)
        if (arg2 != null) {
            intent.putExtra(IntentKeys.FILE_SELECTION_FILTER_SUFFIX, arg2)
        }
        intent.putExtra(IntentKeys.FILE_SELECTION_MODE, arg3)
        if (activity is AnimActionablePage) {
            activity.mStartActivityForResult(intent, arg1)
        } else {
            activity.startActivityForResult(intent, arg1)
        }
    }

}