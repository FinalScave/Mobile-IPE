package com.qiplat.develop.page.module.setting

import android.annotation.SuppressLint
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.develop.AppConfig
import com.qiplat.develop.BuildConfig
import com.qiplat.develop.R
import com.qiplat.open.ui.module.text.QiLinkTextView
import com.qiplat.develop.framework.InternalActionKeys
import com.rapid.api.Platform
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.ext.app.PageNames
import com.rapid.api.framework.common.setting.SettingsBuilder
import com.rapid.api.framework.common.setting.SettingsService
import com.rapid.util.android.LocaleUtils.isChinese
import com.qiplat.open.ui.util.VibratorUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class AppSettings : AbstractSettings() {

    private val scope = CoroutineScope(Dispatchers.IO)

    private lateinit var settingsContainer: ViewGroup
    private lateinit var settingsProvider: SettingsService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.initialize(R.layout.activity_settings_app, R.string.title_setting)
    }

    @SuppressLint("SimpleDateFormat")
    override fun initViews() {
        this.settingsProvider = Platform.getService(CommonServiceKeys.SETTINGS)

        this.settingsContainer = findViewById(R.id.settings_container)

        val versionView = findViewById<TextView>(R.id.setting_top_version)
        versionView.text = BuildConfig.VERSION_NAME

        initICPCode()
        initOnClick()

        buildSettings()
    }

    override fun getSettingsContainer(): ViewGroup {
        return settingsContainer
    }

    override fun getBuilderId(): String {
        return SettingsBuilder.ID_ROOT
    }

    override fun getSubSettingsClass(): Class<out AbstractSettings> {
        return ExtSettings::class.java
    }

    @SuppressLint("SetTextI18n")
    private fun initICPCode() {
        val icpCodeTextView = findViewById<QiLinkTextView>(R.id.setting_bottom_icp_code)
        if (isChinese() && AppConfig.Info.ICP_CODE.isNotEmpty()) {
            icpCodeTextView.visibility = View.VISIBLE
            icpCodeTextView.typeface = Typeface.DEFAULT
            icpCodeTextView.appendText("ICP备案号：")
            icpCodeTextView.appendLink(AppConfig.Info.ICP_CODE, "https://beian.miit.gov.cn")
            icpCodeTextView.setOnLinkClickListener {
                getService(CommonServiceKeys.QUICK_PAGE).openBrowser(it)
            }
        } else {
            icpCodeTextView.visibility = View.GONE
        }
    }

    private fun initOnClick() {
        findViewById<LinearLayoutCompat>(R.id.setting_version).setOnClickListener {
            VibratorUtils.click(this)
            Platform.getFramework().performAction0(InternalActionKeys.CHECK_UPDATE)
        }
    }
}