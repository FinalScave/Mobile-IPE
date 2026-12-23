package com.qiplat.cloud.api

import com.google.protobuf.ByteString
import com.google.protobuf.Message
import com.qiplat.cloud.api.data.CloudResponse
import com.qiplat.cloud.protocol.IPE
import com.qiplat.cloud.protocol.IPE.ServerResponse
import com.qiplat.cloud.protocol.clientRequest
import com.qiplat.cloud.protocol.requestInfo
import com.qiplat.cloud.service.CloudContext
import com.qiplat.cloud.service.CloudServiceImpl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.Calendar

abstract class CloudApi(val context: CloudContext, val httpClient: OkHttpClient) {
    companion object {
        @JvmStatic
        val PROTOBUF_TYPE = "application/x-protobuf".toMediaType()
    }

    @Throws(IOException::class)
    fun <T: Message> postMessage(
        url: String,
        message: Message?,
        dataParser: ((bytes: ByteString) -> T)? = null,
        requireToken: Boolean = false
    ): CloudResponse<T> {
        if (requireToken) {
            tryRefreshAccessToken()
        }
        val requestData = clientRequest {
            this.requestInfo = requestInfo {
                this.client = context.clientType
                this.requestTime = System.currentTimeMillis()
            }
            if (message != null) {
                this.data = message.toByteString()
            }
        }
        val body = requestData.toByteArray().toRequestBody(PROTOBUF_TYPE)
        val request = Request.Builder().url(context.baseUrl + url).post(body).build()
        val bytes = httpClient.newCall(request).execute().body?.bytes()
            ?: throw IOException("Server response failed")
        val serverResponse = ServerResponse.parseFrom(bytes)
        if (dataParser == null) {
            return CloudResponse(serverResponse.responseInfo, null)
        }
        val data = if (serverResponse.data.isEmpty) null else dataParser(serverResponse.data)
        return CloudResponse(serverResponse.responseInfo, data)
    }

    @Throws(IOException::class)
    fun <T : Message> getMessage(
        url: String,
        dataParser: (bytes: ByteString) -> T,
        requireToken: Boolean = false
    ): CloudResponse<T> {
        if (requireToken) {
            tryRefreshAccessToken()
        }
        val request = Request.Builder().url(context.baseUrl + url).get().build()
        val bytes = httpClient.newCall(request).execute().body?.bytes()
            ?: throw IOException("Server response failed")
        val serverResponse = ServerResponse.parseFrom(bytes)
        val data = if (serverResponse.data.isEmpty) null else dataParser(serverResponse.data)
        return CloudResponse(serverResponse.responseInfo, data)
    }

    private fun tryRefreshAccessToken() {
        val refreshToken = context.userStore.refreshToken ?: return
        val accessToken = context.userStore.accessToken
        val currentMillis = Calendar.getInstance(CloudServiceImpl.ZONE_BEIJING).timeInMillis
        if ((accessToken == null
                    || (currentMillis + CloudServiceImpl.TIME_REQUEST_MAX) > accessToken.expiresAt)
            && (currentMillis + CloudServiceImpl.TIME_REQUEST_MAX) < refreshToken.expiresAt
        ) {
            val tokenRequest = Request.Builder()
                .url(context.baseUrl + "/user/access")
                .get()
                .header(CloudServiceImpl.KEY_REFRESH_TOKEN, refreshToken.content)
                .build()
            httpClient.newCall(tokenRequest).execute().body?.bytes()?.also {
                val serverResponse = ServerResponse.parseFrom(it)
                if (!serverResponse.data.isEmpty) {
                    val newAccessToken = IPE.Token.parseFrom(serverResponse.data)
                    context.userStore.saveToken(newAccessToken, refreshToken)
                }
            }
        }
    }
}
