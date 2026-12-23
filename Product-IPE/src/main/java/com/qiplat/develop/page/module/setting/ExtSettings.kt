package com.qiplat.develop.page.module.setting

import android.os.Bundle
import android.view.ViewGroup
import com.qiplat.develop.R

class ExtSettings : AbstractSettings() {

    private lateinit var titleString: String
    private lateinit var settingsContainer: ViewGroup
    private var builderId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val intent = intent
        val builderId = intent.getStringExtra(BUILDER_ID)
        if (builderId == null) {
            mFinish()
            return
        }
        this.titleString = intent.getStringExtra(ITEM_TITLE) ?: getString(R.string.title_setting)
        this.builderId = builderId
        this.initialize(R.layout.activity_settings_ext, titleString)

        buildSettings()
    }

    override fun initViews() {
        this.settingsContainer = findViewById(R.id.settings_container)
    }

    override fun getSettingsContainer(): ViewGroup {
        return settingsContainer
    }

    override fun getBuilderId(): String? {
        return builderId
    }

    override fun getSubSettingsClass(): Class<out AbstractSettings> {
        return ExtSettings::class.java
    }
}