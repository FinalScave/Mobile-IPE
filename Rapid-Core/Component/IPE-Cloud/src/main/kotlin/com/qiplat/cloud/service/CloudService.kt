package com.qiplat.cloud.service

import com.qiplat.cloud.api.CloudApi
import com.qiplat.cloud.protocol.IPE
import com.rapid.framework.data.Key
import com.rapid.framework.service.Service
import kotlin.reflect.KClass

interface CloudService : Service {
    companion object {
        @JvmField
        val KEY = Key(CloudService::class.java)
    }

    fun getLoginState(): LoginState

    fun getCacheUserInfo(): IPE.UserInfoView?

    fun logout()

    fun <T : CloudApi> getApi(klass: Class<T>) : T

    fun <T : CloudApi> getApi(klass: KClass<T>) : T {
        return getApi(klass.java)
    }
}

enum class LoginState {
    NONE,
    ACTIVE,
    EXPIRED
}