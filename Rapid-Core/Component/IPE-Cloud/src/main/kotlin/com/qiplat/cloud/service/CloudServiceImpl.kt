package com.qiplat.cloud.service

import com.coder.vincent.sharp_retrofit.BuildConfig
import com.qiplat.cloud.api.CloudApi
import com.qiplat.cloud.protocol.IPE
import com.qiplat.cloud.service.util.HttpLoggingInterceptor
import com.rapid.api.ext.framework.LazyService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * 云服务功能环境
 * @author Scave
 */
class CloudServiceImpl(private val context: CloudContext) : LazyService(), CloudService {
    companion object {
        const val KEY_CONTENT_TYPE = "Content-Type"
        const val CONTENT_TYPE_PROTOBUF = "x-application/protobuf"
        const val KEY_DEVICE_TYPE = "Device-Type"
        const val DEVICE_TYPE_ANDROID = "Android"
        const val KEY_DEVICE_MAC = "Device-Mac"
        const val KEY_ACCESS_TOKEN = "Access-Token"
        const val KEY_REFRESH_TOKEN = "Refresh-Token"
        @JvmField
        val ZONE_BEIJING = TimeZone.getTimeZone("Asia/Shanghai")
        const val TIME_REQUEST_MAX = 25_000L
    }

    private var okHttpClient: OkHttpClient? = null
    private var apiCache = ArrayList<CloudApi>(4)

    override fun doInitialize() {
        okHttpClient = OkHttpClient().newBuilder()
            .addNetworkInterceptor(DefaultInterceptor())
            .connectTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .apply {
                if (BuildConfig.DEBUG) {
                    val loggingInterceptor = HttpLoggingInterceptor()
                    addNetworkInterceptor(loggingInterceptor)
                }
            }
            .build()
    }

    override fun getLoginState(): LoginState {
        val refreshToken = context.userStore.refreshToken ?: return LoginState.NONE
        val currentMillis = Calendar.getInstance(ZONE_BEIJING).timeInMillis
        if ((currentMillis + TIME_REQUEST_MAX) > refreshToken.expiresAt) {
            context.userStore.removeToken()
            return LoginState.EXPIRED
        }
        return LoginState.ACTIVE
    }

    override fun getCacheUserInfo(): IPE.UserInfoView? {
        return context.userStore.userInfo
    }

    override fun logout() {
        context.userStore.removeToken()
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : CloudApi> getApi(klass: Class<T>): T {
        var api = apiCache.find { it.javaClass == klass }
        return when (api != null) {
            true -> api as T
            else -> {
                api = klass.getConstructor(
                    CloudContext::class.java,
                    OkHttpClient::class.java
                ).newInstance(context, okHttpClient)
                apiCache.add(api)
                api
            }
        }
    }

    override fun dispose() {
        super.dispose()
        apiCache.clear()
    }

    private inner class DefaultInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            return defaultProceed(chain, context.userStore.accessToken?.content)
        }

        private fun defaultProceed(chain: Interceptor.Chain, accessToken: String? = null): Response {
            return chain.proceed(
                chain.request().newBuilder().apply {
                    addHeader(KEY_CONTENT_TYPE, CONTENT_TYPE_PROTOBUF)
                    addHeader(KEY_DEVICE_TYPE, DEVICE_TYPE_ANDROID)
                    addHeader(KEY_DEVICE_MAC, context.deviceId)
                    accessToken?.also {
                        addHeader(KEY_ACCESS_TOKEN, it)
                    }
                }.build()
            )
        }
    }
}
