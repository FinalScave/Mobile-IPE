package studio.androjs.project.file

import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.PSObjectFilter
import studio.androjs.project.AndroJsProject

class PluginLockConcealer : PSObjectFilter {
    override fun test(psObject: PSObject): Boolean {
        if (!psObject.isDirectory && psObject.name == AndroJsProject.PLUGIN_LOCK) {
            return false
        }
        return true
    }
}