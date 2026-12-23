package com.rapid.program.impl.js.x5.module

import android.content.Context
import com.rapid.api.Platform
import com.rapid.boot.annotation.JSModule
import com.rapid.util.file.FileUtils
import java.io.File as IOFile

@JSModule
class File(applicationContext: Context?) : Module(applicationContext) {
    fun getPrivatePath(): String? {
        return Platform.getSystemPath().privateRootPath
    }

    fun getPublicPath(): String? {
        return Platform.getSystemPath().publicRootPath
    }

    fun read(path: String?): String? {
        return FileUtils.readFile(path)
    }

    fun write(path: String?, content: String?) {
        FileUtils.writeFile(content, path)
    }

    fun append(path: String?, content: String?) {
        FileUtils.appendWrite(content, IOFile(path))
    }
}
