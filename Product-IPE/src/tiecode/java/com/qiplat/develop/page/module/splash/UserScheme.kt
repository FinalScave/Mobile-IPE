package com.qiplat.develop.page.module.splash

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.qiplat.develop.R
import com.rapid.android.ui.app.SimpleActivity
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.check.QiCheckView
import com.qiplat.open.ui.module.text.QiLinkTextView
import com.qiplat.develop.page.module.browser.Browser
import com.rapid.api.ext.app.PageNames
import com.rapid.api.framework.common.intent.IntentKeys
import com.rapid.api.framework.common.setting.AppSettingKeys
import com.rapid.util.android.LocaleUtils.isChinese

/**
 * 用户须知界面
 */
class UserScheme : SimpleActivity() {
    private lateinit var userSchemeCheck : QiCheckView
    private lateinit var userPrivacyCheck : QiCheckView
    private lateinit var userSchemeText : QiLinkTextView
    private lateinit var userPrivacyText : QiLinkTextView
    private lateinit var enterCloudButton : QiButton
    private val URL_SCHEME = "file:///android_asset/web/userSchema" + (if (isChinese()) "-zh" else "") + "/index.html"
    private val URL_PRIVACY = "file:///android_asset/web/userPrivacy" + (if (isChinese()) "-zh" else "") + "/index.html"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_scheme)
        initViews()
    }

    private fun initViews() {
        this.userSchemeCheck = findViewById(R.id.user_scheme_check)
        this.userPrivacyCheck = findViewById(R.id.user_privacy_check)
        this.userSchemeText = findViewById(R.id.user_scheme_check_text)
        this.userPrivacyText = findViewById(R.id.user_privacy_check_text)
        this.enterCloudButton = findViewById(R.id.user_scheme_enter_cloud)
        //添加文本
        userSchemeText.appendText(getString(R.string.text_me_read_start))
        userSchemeText.appendLink(getString(R.string.text_me_read_schema), URL_SCHEME)
        userSchemeText.appendText(getString(R.string.text_me_read_agree))

        userPrivacyText.appendText(getString(R.string.text_me_read_start))
        userPrivacyText.appendLink(getString(R.string.text_me_read_privacy), URL_PRIVACY)
        userPrivacyText.appendText(getString(R.string.text_me_read_known))
        //设置事件
        userSchemeText.setOnLinkClickListener {
            val intent = Intent(this, Browser::class.java)
            intent.putExtra(IntentKeys.WEB_URL, it)
            startActivity(intent)
        }
        userPrivacyText.setOnLinkClickListener {
            val intent = Intent(this, Browser::class.java)
            intent.putExtra(IntentKeys.WEB_URL, it)
            startActivity(intent)
        }
        enterCloudButton.setOnClickListener {
            checkEnter(true)
        }
    }

    private fun checkEnter(standalone: Boolean) {
        if (!userSchemeCheck.isChecked) {
            Toast.makeText(this, R.string.tip_read_schema_first, Toast.LENGTH_LONG).show()
            return
        }
        if (!userPrivacyCheck.isChecked) {
            Toast.makeText(this, R.string.tip_read_privacy_first, Toast.LENGTH_LONG).show()
            return
        }
        val settingProvider = getSharedPreferences()
        settingProvider.putBoolean(AppSettingKeys.USER_SCHEME_READ, true)
        settingProvider.putBoolean(AppSettingKeys.USE_STANDALONE_UI, standalone)
        settingProvider.commit()
        val myIntent = Intent(this, Splash::class.java)
        startActivity(myIntent)
        overridePendingTransition(R.anim.window_fade_in, R.anim.window_fade_out)
        finish()
    }
}
