package com.qiplat.cloud.api.data

import cn.hutool.http.HttpStatus
import com.google.protobuf.Message
import com.qiplat.cloud.protocol.IPE.ResponseInfo

data class CloudResponse<T: Message>(
    val responseInfo: ResponseInfo,
    val data: T?
) {
    fun isHttpOk(): Boolean {
        return responseInfo.status == HttpStatus.HTTP_OK
    }

    fun getMessage(): String? = responseInfo.message
}