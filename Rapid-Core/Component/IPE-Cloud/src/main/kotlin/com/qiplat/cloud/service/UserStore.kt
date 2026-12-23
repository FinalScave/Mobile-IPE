package com.qiplat.cloud.service

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.qiplat.cloud.protocol.IPE.Token
import com.qiplat.cloud.protocol.IPE.UserInfoView

class UserStore(private val applicationContext: Context) {
    companion object {
        const val SP_NAME = "cloud_user"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_USER_INFO = "user_info"
    }

    private val preferences: SharedPreferences =
        applicationContext.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)
    var accessToken: Token? = null
        private set
    var refreshToken: Token? = null
        private set
    var userInfo: UserInfoView? = null
        private set

    init {
        val accessTokenBase64 = preferences.getString(KEY_ACCESS_TOKEN, null)
        val refreshTokenBase64 = preferences.getString(KEY_REFRESH_TOKEN, null)
        val userInfoBase64 = preferences.getString(KEY_USER_INFO, null)
        if (accessTokenBase64 != null) {
            this.accessToken = Token.parseFrom(Base64.decode(accessTokenBase64, Base64.DEFAULT))
        }
        if (refreshTokenBase64 != null) {
            this.refreshToken = Token.parseFrom(Base64.decode(refreshTokenBase64, Base64.DEFAULT))
        }
        if (userInfoBase64 != null) {
            this.userInfo = UserInfoView.parseFrom(Base64.decode(userInfoBase64,  Base64.DEFAULT))
        }
    }

    fun saveToken(accessToken: Token, refreshToken: Token) {
        this.accessToken = accessToken
        this.refreshToken = refreshToken
        preferences.edit().also {
            val accessTokenBase64 = Base64.encodeToString(accessToken.toByteArray(), Base64.DEFAULT)
            val refreshTokenBase64 = Base64.encodeToString(refreshToken.toByteArray(), Base64.DEFAULT)
            it.putString(KEY_ACCESS_TOKEN, accessTokenBase64)
            it.putString(KEY_REFRESH_TOKEN, refreshTokenBase64)
        }.apply()
    }

    fun removeToken() {
        this.accessToken = null
        this.refreshToken = null
        preferences.edit().also {
            it.remove(KEY_ACCESS_TOKEN)
            it.remove(KEY_REFRESH_TOKEN)
        }.apply()
    }

    fun saveUserInfo(userInfo: UserInfoView) {
        this.userInfo = userInfo
        preferences.edit().also {
            val userInfoBase64 = Base64.encodeToString(userInfo.toByteArray(), Base64.DEFAULT)
            it.putString(KEY_USER_INFO, userInfoBase64)
        }.apply()
    }
}