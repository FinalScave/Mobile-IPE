package com.qiplat.develop.page.main

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.qiplat.develop.R
import com.qiplat.develop.framework.InternalActionKeys
import com.qiplat.develop.framework.program.inner.ProgramServiceImpl
import com.qiplat.develop.page.main.bottom.AppBarFragment
import com.qiplat.develop.viewmodel.main.MainViewModel
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.api.Platform
import com.rapid.api.component.page.main.MainPage
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.intent.IntentKeys
import com.rapid.api.framework.common.intent.RequestCode
import com.rapid.api.framework.program.ProgramServiceKeys
import com.rapid.framework.program.ProgramInstaller
import com.rapid.framework.program.wrapper.ProgramWrapper
import com.rapid.program.impl.manager.ProgramManagerImpl
import com.rapid.util.file.FileUtils


class IPEMain : AbstractMain(), MainPage {

    companion object {
        private const val TAG_BOTTOM_APP_BAR = "main_bottom_app_bar"
    }

    private lateinit var bottomAppBar: AppBarFragment
    private lateinit var topHotView: View
    private lateinit var topTopicView: View
    private lateinit var viewModel: MainViewModel

    @SuppressLint("NonConstantResourceId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.initialize(R.layout.activity_ide_main, R.string.title_project)
        this.topHotView = findViewById(R.id.top_bar_hot)
        this.topTopicView = findViewById(R.id.top_bar_topic)
        this.viewModel = getViewModel(MainViewModel::class.java)
        // 获得权限后的初始化工作
        val startupProvider = getService(CommonServiceKeys.STARTUP)
        startupProvider.ensureNoMediaFile()
        // 检测更新
        checkUpdate()
        // 检测用户使用资格
        //checkUserLicense()
        // 显示插件加载错误
        checkHasPluginActivateError()

        bindViewModel()
    }

    override fun initViews() {
        // 初始化fragment
        this.initNavigationBar()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        bottomAppBar.onActivityResult(requestCode, resultCode, data)
        if (requestCode != RequestCode.SELECT_PLUGIN_INSTALL || resultCode != Activity.RESULT_OK || data == null) {
            return
        }
        val path = data.getStringExtra(IntentKeys.FILE_SELECTION_RESULT)
        if (path != null) {
            this.mSetProgressVisibility(true)
            installPlugin(path)
        }
    }

    private fun bindViewModel() {
        withState(viewModel.showHot) {
            topHotView.visibility = if (it) View.VISIBLE else View.GONE
        }
        withState(viewModel.showTopic) {
            topTopicView.visibility = if (it) View.VISIBLE else View.GONE
        }
    }

    private fun initNavigationBar() {
        val restoredFragment = supportFragmentManager.findFragmentByTag(TAG_BOTTOM_APP_BAR)
            ?: supportFragmentManager.findFragmentById(R.id.main_fragment_bottom_bar)
        if (restoredFragment is AppBarFragment) {
            bottomAppBar = restoredFragment
            return
        }

        bottomAppBar = AppBarFragment()
        supportFragmentManager.beginTransaction()
            .replace(R.id.main_fragment_bottom_bar, bottomAppBar, TAG_BOTTOM_APP_BAR)
            .commit()
    }

    private fun checkUpdate() {
        Platform.getFramework().performAction0(InternalActionKeys.CHECK_UPDATE)
    }

    private fun checkUserLicense() {
        Platform.getFramework().performAction0(InternalActionKeys.CHECK_USER_LICENSE)
    }

    private fun checkHasPluginActivateError() {
        val service = getService(ProgramServiceKeys.PROGRAM) as ProgramServiceImpl
        service.errors?.apply {
            val builder = StringBuilder()
            this.forEach {
                builder.append("${it.first.getModel().name} activate failed：" + it.second)
                builder.append("\n\n")
            }
            QiBottomDialog.show(
                this@IPEMain,
                getString(R.string.plugin_activate_error),
                builder.toString()
            )
            service.errors?.clear()
            service.errors = null
        }
    }

    private fun installPlugin(path: String) {
        val pluginManager = ProgramManagerImpl.getInstance()
        pluginManager.installProgram(
            getApplicationContext(),
            path,
            object : ProgramInstaller.InstallProgramCallback {

                override fun onFailure(msg: String?) {
                    runOnUiThread {
                        Toast.makeText(this@IPEMain, msg, Toast.LENGTH_LONG).show()
                    }
                }

                override fun onSuccess(wrapper: ProgramWrapper<*, *, *>, needReboot: Boolean) {
                    try {
                        if (needReboot) {
                            runOnUiThread {
                                QiBottomDialog.show(
                                    this@IPEMain,
                                    getString(R.string.text_tip),
                                    getString(R.string.tip_plugin_install_require_reboot)
                                )
                            }
                        } else {
                            ProgramManagerImpl.getInstance().activateProgram(wrapper)
                            runOnUiThread {
                                QiBottomDialog.show(
                                    this@IPEMain,
                                    getString(R.string.text_tip),
                                    getString(R.string.tip_plugin_install_start)
                                )
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        FileUtils.delete(wrapper.getModel().programDir)
                        runOnUiThread {
                            Toast.makeText(
                                this@IPEMain,
                                getString(R.string.tip_plugin_install_load_fail),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            })
    }
}
