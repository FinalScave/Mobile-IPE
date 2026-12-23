package com.rapid.program.impl.js.x5.module

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.rapid.boot.annotation.JSModule
import com.rapid.program.impl.js.x5.X5JSBridge


@JSModule
class Clipboard(context: Context) : Module(context) {
    companion object {
        fun getText(context: Context): String? {
            return (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).run {
                val clipData = primaryClip
                if (clipData != null && clipData.itemCount > 0) {
                    clipData.getItemAt(0).text.toString()
                } else null
            }
        }
    }

    fun getText(): String? {
        return getText(applicationContext)
    }

    fun setText(text: String?) {
        (applicationContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).apply {
            setPrimaryClip(ClipData.newPlainText(X5JSBridge.TAG, text))
        }
    }
}