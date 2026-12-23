package com.qiplat.develop.framework.program.inner

import android.net.Uri
import android.util.Log
import android.widget.Toast
import com.qiplat.develop.DefaultPlugins
import com.rapid.api.ext.file.PublicPath
import com.rapid.api.ext.framework.BaseService
import com.rapid.api.framework.program.ProgramActionKeys
import com.rapid.api.framework.program.builtin.ProgramService
import com.rapid.framework.Rapid
import com.rapid.framework.program.ProgramInstaller
import com.rapid.framework.program.ProgramManager
import com.rapid.framework.program.android.DvmPlugin
import com.rapid.framework.program.model.ProgramModel
import com.rapid.framework.program.util.ProgramVersion
import com.rapid.framework.program.wrapper.ProgramWrapper
import com.rapid.program.impl.manager.ProgramManagerImpl
import com.rapid.util.file.FileUtils
import org.json.JSONObject
import java.io.File
import java.io.IOException

class ProgramServiceImpl : BaseService(), ProgramService {
    companion object {
        const val TAG = "ProgramServiceImpl"
    }

    private val programManager = ProgramManagerImpl.getInstance()
    internal var errors: ArrayList<Pair<ProgramWrapper<*, *, *>, String?>>? = null

    init {
        val framework = Rapid.getInstance()
        framework.registerAction(
            ProgramActionKeys.LOAD_BUILTIN_PROGRAM,
            LoadBuiltinProgramActionImpl()
        )
    }

    override fun loadBuiltinProgram() {
        framework.performAction0(ProgramActionKeys.LOAD_BUILTIN_PROGRAM)
    }

    override fun loadInternalProgram() {
        scanPrograms(DefaultPlugins.getInternalPluginDir(applicationContext))
    }

    override fun loadThirdPartyPrograms() {
        val pluginDir = File(systemPath.getPublicPath(PublicPath.PROGRAMS))
        disableUnsupportedPrograms(pluginDir)
        scanPrograms(pluginDir)
    }

    override fun activateAllPrograms() {
        var errorMsg = ""
        programManager.activateAllPrograms(object : ProgramManager.OnProgramActivateListener {
            override fun onActivateSuccess(wrapper: ProgramWrapper<*, *, *>) {

            }

            override fun onActivateFailure(wrapper: ProgramWrapper<*, *, *>, message: String?) {
                if (errors == null) {
                    errors = ArrayList()
                }
                errors?.add(wrapper to message)
                val msg = "${wrapper.getModel().name} activate failed：" + message
                errorMsg += msg + "\n"
            }
        })
        if (errorMsg != "") {
            Log.e(TAG, errorMsg)
        }
    }

    override fun installProgram(path: String?, callback: ProgramInstaller.InstallProgramCallback?) {
        programManager.installProgram(applicationContext, path, callback)
    }

    override fun installProgram(uri: Uri?, callback: ProgramInstaller.InstallProgramCallback?) {
        programManager.installProgram(applicationContext, uri, callback)
    }

    override fun openProgram(id: String?, uri: Uri?) {
        val program = programManager.findProgram(id)
        if (program is DvmPlugin) {
            program.openByUri(uri)
        }
    }

    private fun scanPrograms(pluginStorageDir: File) {
        try {
            val context = getApplicationContext()
            ProgramManagerImpl.getInstance().scanProgramsFromDir(
                context,
                pluginStorageDir,
                object :
                    ProgramManager.OnProgramScanListener {
                    override fun onScanSuccess(wrapper: ProgramWrapper<*, *, *>) {
                        //do nothing
                    }

                    override fun onScanFailure(message: String) {
                        val tip = "Plugin load failed: $message"
                        Toast.makeText(applicationContext, tip, Toast.LENGTH_LONG).show()
                        Log.e(TAG, tip)
                    }
                })
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun disableUnsupportedPrograms(pluginStorageDir: File) {
        if (!pluginStorageDir.exists() || !pluginStorageDir.isDirectory) {
            return
        }
        val programDirs = pluginStorageDir.listFiles() ?: return
        for (programDir in programDirs) {
            val propertyFile = File(programDir, ProgramModel.FILE_PROPERTY)
            if (!propertyFile.exists()) {
                continue
            }
            try {
                val root = JSONObject(FileUtils.readFile(propertyFile))
                val minSupport = root.optInt(ProgramModel.MIN_VERSION, 1)
                val message = ProgramVersion.getUnsupportedMessage(minSupport) ?: continue
                if (!root.optBoolean(ProgramModel.ENABLED, true)) {
                    continue
                }
                root.put(ProgramModel.ENABLED, false)
                FileUtils.writeFile(root.toString(3), propertyFile)
                Log.w(TAG, "Disable unsupported plugin ${root.optString(ProgramModel.NAME)}: $message")
            } catch (e: Exception) {
                Log.e(TAG, "Check plugin compatibility failed: ${programDir.name}", e)
            }
        }
    }
}
