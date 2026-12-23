package com.qiplat.develop.page.module.splash

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.transition.Explode
import android.widget.Toast
import androidx.appcompat.widget.AppCompatTextView
import com.permissionx.guolindev.PermissionX
import com.qiplat.develop.App
import com.qiplat.develop.AppConfig
import com.qiplat.develop.BuildConfig
import com.qiplat.develop.R
import com.qiplat.develop.page.main.IPEMain
import com.qiplat.develop.page.module.welcome.Welcome
import com.qiplat.open.ui.widget.dialog.QiBottomSampleTipsDialog
import com.rapid.android.ui.app.SimpleActivity
import com.rapid.api.component.page.start.StartPage
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.intent.IntentLaunchHandler.LaunchPresentation
import com.rapid.api.framework.common.setting.AppSettingKeys
import com.rapid.api.framework.program.ProgramServiceKeys
import com.rapid.api.kotlin.runSafeBlocking
import com.rapid.api.kotlin.runSafeUI
import com.rapid.util.android.AssetUtils
import com.rapid.util.android.ContextUtils
import com.rapid.util.android.LocaleUtils.isChinese
import com.rapid.util.android.ShizukuUtils
import com.rapid.util.android.StatusBarUtils
import rikka.shizuku.Shizuku
import rikka.shizuku.Shizuku.OnRequestPermissionResultListener
import java.io.IOException


class Splash : SimpleActivity(), StartPage {

    private lateinit var shizukuUtils: ShizukuUtils

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        StatusBarUtils.setTranslucentStatus(this)
        this.setContentView(R.layout.activity_splash)
        val icpCodeView = findViewById<AppCompatTextView>(R.id.splash_icp_code)
        icpCodeView.text = AppConfig.Info.ICP_CODE
        // 由于QiStudio启动页背景为白色, ICP备案码颜色需要改成暗色
        if (AppConfig.isStudio()) {
            icpCodeView.setTextColor(ContextUtils.getColor(this, R.color.black))
        } else {
            icpCodeView.setTextColor(ContextUtils.getColor(this, R.color.textColorSecondary))
        }

        window.enterTransition = Explode().setDuration(100)
        window.exitTransition = Explode().setDuration(100)

        shizukuUtils = ShizukuUtils(this)

        // 注册Shizuku权限后绑定服务
        shizukuUtils.setRequestPermissionResultListener { _, grantResult ->
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                if (shizukuUtils.hasPermission()) {
                    shizukuUtils.bindService()
                }
            }
        }

        try {
            if (shizukuUtils.hasPermission()) {
                shizukuUtils.bindService()
            }
        }catch (e: Exception) {
            e.printStackTrace()
        }

        if (!PermissionX.isGranted(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            showPermissionDialog()
        } else {
            doAction()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Activity销毁时移除授权监听
        shizukuUtils.unbindService()
        shizukuUtils.removeRequestPermissionResultListener()
    }

    @SuppressLint("WrongConstant")
    private fun doAction() {
        val startupProvider = getService(CommonServiceKeys.STARTUP)
        if (startupProvider.isFirstStart) {
            val myIntent = Intent(this, Welcome::class.java)
            startActivity(myIntent)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(
                    OVERRIDE_TRANSITION_OPEN,
                    R.anim.window_fade_in,
                    R.anim.window_fade_out
                )
            } else {
                overridePendingTransition(R.anim.window_fade_in, R.anim.window_fade_out)
            }
            finish()
            // 写入数据
            val sharedPreferences = sharedPreferences
            sharedPreferences.putBoolean(AppSettingKeys.APP_FIRST_START, false)
            sharedPreferences.commit()
            return
        }
        if (!startupProvider.isUserSchemaRead) {
            val myIntent = Intent(this, UserScheme::class.java)
            startActivity(myIntent)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(
                    OVERRIDE_TRANSITION_OPEN,
                    R.anim.window_fade_in,
                    R.anim.window_fade_out
                )
            } else {
                overridePendingTransition(R.anim.window_fade_in, R.anim.window_fade_out)
            }
            finish()
            return
        }
        if (!App.pluginInitialized) {
            App.initPlugins()
        }

        val it = intent
        if (it != null && it.`data` != null) {
            val uri = it.`data`!!
            val scheme = uri.scheme
            val path = uri.path
            path?.let {
                if (BuildConfig.PLUGIN_SCHEMA == scheme) {
                    openPlugin(path, uri)
                } else {
                    importFile(uri)
                }
            }
        } else {
            doSplash()
        }
    }

    private fun openPlugin(packageName: String, uri: Uri) {
        var pkg = packageName
        if (pkg.startsWith('/')) {
            pkg = pkg.substring(1)
        }
        getService(ProgramServiceKeys.PROGRAM).openProgram(pkg, uri)
    }

    private fun importFile(uri: Uri) {
        val importFileProvider = getService(CommonServiceKeys.INTENT_LAUNCH)
        val option = importFileProvider.getAvailableHandler(uri)
        if (option == null) {
            toastAndFinish(R.string.tip_invalid_file)
        } else {
            option.handleFile(this, uri, object :
                LaunchPresentation {
                override fun run(runnable: Runnable?) {
                    runSafeUI(this@Splash) {
                        runnable?.run()
                        finish()
                    }
                }

                override fun enterApp(message: String?, duration: Int) {
                    runSafeUI(this@Splash) {
                        Toast.makeText(this@Splash, message, duration).show()
                        doSplash()
                    }
                }

                override fun exitApp(message: String?, duration: Int) {
                    toastAndFinish(message, duration)
                }
            })
        }
    }

    private fun toastAndFinish(textResId: Int) {
        toastAndFinish(getString(textResId), Toast.LENGTH_LONG)
    }

    private fun toastAndFinish(message: String?, duration: Int) {
        runOnUiThread {
            Toast.makeText(this, message, duration).show()
        }
        runSafeBlocking {
            Thread.sleep(1000)
            runSafeUI(this) {
                finish()
                Process.killProcess(Process.myPid())
            }
        }
    }

    @SuppressLint("WrongConstant")
    private fun doSplash() {
        val handler = Handler(Looper.getMainLooper())
        handler.postDelayed({
            this.startActivity(Intent(this@Splash, IPEMain::class.java))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(
                    OVERRIDE_TRANSITION_OPEN,
                    R.anim.window_fade_in,
                    R.anim.window_fade_out
                )
            } else {
                overridePendingTransition(R.anim.window_fade_in, R.anim.window_fade_out)
            }
            this.finish()
        }, 1500)
    }

    private fun showPermissionDialog() {
        val filename = "data/permission/permission_tips" + (if (isChinese()) "-zh" else "") + ".txt"
        val content: String = try {
            AssetUtils.readAsset(this, filename)
        } catch (e: IOException) {
            ""
        }
        val dialog = QiBottomSampleTipsDialog.make(this)
            .setTitle(R.string.text_getiing_started)
            .setContent(content)
            .setCancelable(false)
        dialog.setPositiveButton(R.string.text_ok) {
            dialog.dismiss()
            requestPermissions()
        }
        dialog.setNegativeButton(R.string.text_cancel) {
            dialog.dismiss()
            finish()
        }
        dialog.show()
    }

    private fun requestPermissions() {
        // ShizukuProvider采用动态权限申请，这里不用改

        val permissions = mutableListOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.INSTALL_PACKAGES
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            permissions.add(Manifest.permission.MANAGE_EXTERNAL_STORAGE)
        }
        val mediator = PermissionX.init(this)
        val builder = mediator.permissions(permissions)
            .onExplainRequestReason { scope, deniedList, beforeRequest ->
                scope.showRequestReasonDialog(
                    deniedList,
                    getString(R.string.text_permission_request_explain),
                    getString(R.string.text_accept), getString(R.string.text_refuse)
                )
            }
        builder.request { _, _, _ ->
            doAction()
        }
    }
}