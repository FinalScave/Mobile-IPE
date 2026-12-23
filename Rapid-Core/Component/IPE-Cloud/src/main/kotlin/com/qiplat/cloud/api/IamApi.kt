package com.qiplat.cloud.api

import com.google.protobuf.Message
import com.qiplat.cloud.api.data.CloudResponse
import com.qiplat.cloud.protocol.IPE.CaptchaType
import com.qiplat.cloud.protocol.IPE.TokenInfo
import com.qiplat.cloud.protocol.IPE.UserInfoView
import com.qiplat.cloud.protocol.userGetCaptchaParams
import com.qiplat.cloud.protocol.userLoginParams
import com.qiplat.cloud.protocol.userRegisterParams
import com.qiplat.cloud.service.CloudContext
import okhttp3.OkHttpClient

/**
 * Created by Scave on 2024/12/2
 */
class IamApi(
    context: CloudContext,
    httpClient: OkHttpClient,
) : CloudApi(context, httpClient) {

    fun getCaptcha(username: String, email: String, captchaType: CaptchaType): CloudResponse<Message> {
        return postMessage("/user/getCaptcha", userGetCaptchaParams {
            this.username = username
            this.email = email
            this.type = captchaType
        })
    }

    fun register(
        username: String,
        password: String,
        email: String,
        captcha: String
    ): CloudResponse<Message> {
        return postMessage("/user/register", userRegisterParams {
            this.username = username
            this.password = password
            this.email = email
            this.captcha = captcha
        })
    }

    fun login(
        username: String,
        password: String
    ): CloudResponse<TokenInfo> {
        val cloudResponse = postMessage("/user/login", userLoginParams {
            this.account = username
            this.password = password
        }, TokenInfo::parseFrom)
        if (cloudResponse.data != null) {
            context.userStore.saveToken(cloudResponse.data.accessToken, cloudResponse.data.refreshToken)
        }
        return cloudResponse
    }

    fun getUserInfo(): CloudResponse<UserInfoView> {
        val response = getMessage("/user/self", UserInfoView::parseFrom, true)
        if (response.data != null) {
            context.userStore.saveUserInfo(response.data)
        }
        return response
    }
}
