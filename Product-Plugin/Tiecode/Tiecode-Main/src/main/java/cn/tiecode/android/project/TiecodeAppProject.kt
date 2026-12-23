package cn.tiecode.android.project

import cn.tiecode.android.project.config.DebugRunConfiguration
import cn.tiecode.android.project.config.DeployRunConfiguration
import cn.tiecode.android.project.config.ReleaseRunConfiguration
import cn.tiecode.android.project.config.RevertTraceRunConfiguration
import cn.tiecode.android.project.model.ConfigModel
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask
import cn.tiecode.android.project.task.compile.CompileWithJavacTask
import cn.tiecode.android.project.task.compile.CompileWithNDKTask
import cn.tiecode.android.project.task.deploy.DeployToDesignerTask
import cn.tiecode.android.project.task.dex.DexAarRClassWithD8Task
import cn.tiecode.android.project.task.dex.DexClassWithD8Task
import cn.tiecode.android.project.task.dex.DexJarWithD8Task
import cn.tiecode.android.project.task.dex.MergeDexWithD8Task
import cn.tiecode.android.project.task.gen.GenAPKTask
import cn.tiecode.android.project.task.jar.ExtractJarResTask
import cn.tiecode.android.project.task.manifest.MergeManifestTask
import cn.tiecode.android.project.task.process.ProcessAarTask
import cn.tiecode.android.project.task.resources.CompileAarResourcesTask
import cn.tiecode.android.project.task.resources.CompileExtraResourcesTask
import cn.tiecode.android.project.task.resources.CompileProjectResourcesTask
import cn.tiecode.android.project.task.resources.LinkAarResourcesTask
import cn.tiecode.android.project.task.resources.LinkAppResourcesTask
import cn.tiecode.android.project.task.sign.SignAPKTask
import cn.tiecode.android.project.task.zipalign.ZipAlignTask
import cn.tiecode.api.PublicPathExt
import cn.tiecode.compiler.component.TCSourceMapping
import cn.tiecode.compiler.component.TCTargetPlatform
import cn.tiecode.compiler.foundation.TCSourceVersion
import cn.tiecode.foundation.project.TieLibKeys
import cn.tiecode.foundation.project.TiecodeProject
import com.rapid.api.Platform
import com.rapid.api.framework.project.ProjectServiceKeys
import com.rapid.api.project.ProjectVariant
import com.rapid.api.project.task.TaskState
import com.rapid.util.file.FileUtils
import java.io.File

class TiecodeAppProject() : TiecodeProject() {
    companion object {
        const val BASE_LIB_NAME = "安卓基本库"
        const val LIB_INSTALL_DIR = "Tiecode/Android"
        const val TARGET_DIR_RES = "res"
        const val TARGET_DIR_ASSETS = "assets"
        const val TARGET_DIR_SRC = "src"
        const val TARGET_DIR_JNI = "jni"
        const val TARGET_DIR_JNI_LIBS = "jniLibs"
        const val TARGET_MANIFEST_NAME = "AndroidManifest.xml"
        const val CACHE_LAYOUT_DIR = "$DIR_CACHE/layout"
        const val LAYOUT_DIR = ".布局"

        // 旧版本的工程
        const val VERSION_1 = 1

        // 新版使用新布局设计的工程
        const val VERSION_2 = 2
    }


    @JvmField
    var configModel = ConfigModel()

    private var sourceMapping: TCSourceMapping? = null

    override fun prepare() {
        try {
            val text = FileUtils.readFile(getChildFile(FILE_PROPERTY))
            configModel.readJSONText(text)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        addDefaultTasks()
        addRunConfiguration(DebugRunConfiguration(this))
        addRunConfiguration(ReleaseRunConfiguration(this))
        addRunConfiguration(DeployRunConfiguration(this))
        addRunConfiguration(RevertTraceRunConfiguration(this))
    }

    @SuppressWarnings("all")
    private fun addDefaultTasks() {
        val tools = Platform.getService(ProjectServiceKeys.TOOLCHAIN)
        val compileWithTiecodecTask =
            AndroidCompileWithTiecodecTask(tools)
        val compileWithNDKTask = CompileWithNDKTask(tools)
        val processAarTask = ProcessAarTask(tools)
        val compileProjectResourcesTask = CompileProjectResourcesTask(tools)
        val compileExtraResourcesTask = CompileExtraResourcesTask(tools)
        val compileAarResourcesTask = CompileAarResourcesTask(tools)
        val mergeManifestTask = MergeManifestTask(tools)
        val linkAarResourcesTask = LinkAarResourcesTask(tools)
        val linkAppResourcesTask = LinkAppResourcesTask(tools)
        val compileWithJavacTask = CompileWithJavacTask(tools)
        val extractJarResTask = ExtractJarResTask(tools)
        val dexClassWithD8Task = DexClassWithD8Task(tools)
        val dexAarRClassWithD8Task = DexAarRClassWithD8Task(tools)
        val dexJarWithD8Task = DexJarWithD8Task(tools)
        val mergeDexWithD8Task = MergeDexWithD8Task(tools)
        val genAPKTask = GenAPKTask(tools)
        val signAPKTask = SignAPKTask(tools)
        val zipAlignTask = ZipAlignTask(tools)
        val deployToDesignerTask = DeployToDesignerTask(tools)
        //构建依赖关系
        zipAlignTask.dependsOn(signAPKTask)
        signAPKTask.dependsOn(genAPKTask)
        deployToDesignerTask.dependsOn(genAPKTask)
        genAPKTask.dependsOn(
            compileWithNDKTask,
            linkAppResourcesTask,
            extractJarResTask,
            mergeDexWithD8Task
        )
        mergeDexWithD8Task.dependsOn(compileWithJavacTask, dexClassWithD8Task,
            dexAarRClassWithD8Task, dexJarWithD8Task)
        compileWithJavacTask.dependsOn(linkAppResourcesTask)
        mergeManifestTask.dependsOn(
            compileAarResourcesTask,
            compileExtraResourcesTask,
            compileProjectResourcesTask
        )
        linkAarResourcesTask.dependsOn(compileAarResourcesTask)
        linkAppResourcesTask.dependsOn(linkAarResourcesTask, mergeManifestTask)
        dexJarWithD8Task.dependsOn(processAarTask)
        extractJarResTask.dependsOn(processAarTask)
        dexAarRClassWithD8Task.dependsOn(linkAarResourcesTask)
        dexClassWithD8Task.dependsOn(compileWithJavacTask, compileWithTiecodecTask)
        compileAarResourcesTask.dependsOn(compileWithTiecodecTask, processAarTask)
        compileProjectResourcesTask.dependsOn(compileWithTiecodecTask)
        compileExtraResourcesTask.dependsOn(compileWithTiecodecTask)
        compileWithNDKTask.dependsOn(compileWithTiecodecTask)
        processAarTask.dependsOn(compileWithTiecodecTask)
        //添加到Project
        addTask(compileWithTiecodecTask)
        addTask(compileWithNDKTask)
        addTask(processAarTask)
        addTask(compileProjectResourcesTask)
        addTask(compileExtraResourcesTask)
        addTask(compileAarResourcesTask)
        addTask(mergeManifestTask)
        addTask(linkAarResourcesTask)
        addTask(linkAppResourcesTask)
        addTask(compileWithJavacTask)
        addTask(extractJarResTask)
        addTask(dexClassWithD8Task)
        addTask(dexAarRClassWithD8Task)
        addTask(dexJarWithD8Task)
        addTask(mergeDexWithD8Task)
        addTask(genAPKTask)
        addTask(signAPKTask)
        addTask(zipAlignTask)
        addTask(deployToDesignerTask)
    }

    override fun getLibInstallDir(): File {
        val libPath = com.rapid.api.Platform.getSystemPath().getPublicPath(PublicPathExt.LIBS)
        return File(libPath, LIB_INSTALL_DIR)
    }

    override fun getNamespace(): String? {
        return configModel.pkgName
    }

    override fun getBaseLibDir(): File? {
        return getChildFile(TieLibKeys.PROJECT_LIB_DIR + File.separator + BASE_LIB_NAME)
    }

    override fun getPlatform(): TCTargetPlatform {
        return TCTargetPlatform.ANDROID
    }

    override fun getSourceVersion(): TCSourceVersion {
        return TCSourceVersion.fromValue(configModel.sourceVersion)
    }

    fun getSourceMapping(): TCSourceMapping? {
        if (sourceMapping == null) {
            val task = tasks.getTask(AndroidCompileWithTiecodecTask.ID)
            if (task.state == TaskState.PREPARE) {
                task.prepare(this, ProjectVariant.DEBUG, com.rapid.api.Platform.getLogger())
            }
            val mappingPath = task.getIntermediatePath(AndroidCompileWithTiecodecTask.LINE_OBJ_NAME)
            try {
                sourceMapping = TCSourceMapping(mappingPath)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return sourceMapping
    }

    fun clearSourceMapping() {
        sourceMapping = null
    }

    fun getLayoutFile(className: String): File {
        return getChildFile("$LAYOUT_DIR/$className.tly")
    }

    fun getVersion(): Int {
        return configModel.projectVersion
    }
}
