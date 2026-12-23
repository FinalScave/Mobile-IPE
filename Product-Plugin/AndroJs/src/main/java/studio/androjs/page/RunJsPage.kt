package studio.androjs.page

import android.os.Bundle
import com.rapid.android.ui.app.RapidPluginPage
import com.rapid.program.impl.js.rhino.RhinoJSRuntime
import studio.androjs.project.running.RunScriptConfig
import java.io.File

class RunJsPage : RapidPluginPage() {
    private val runtime = RhinoJSRuntime()

    override fun onCreate(savedInstanceState: Bundle?) {
        runtime.setJavaObject("activity", this)
        intent.getStringExtra(RunScriptConfig.KEY_SCRIPT)?.let {
            runtime.runScriptFile(File(it))
            runtime.callFunction("onCreate", savedInstanceState)
            runtime.callFunction("main")
        }
    }
}
