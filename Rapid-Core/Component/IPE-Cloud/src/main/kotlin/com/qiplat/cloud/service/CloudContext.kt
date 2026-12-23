package com.qiplat.cloud.service

import android.content.Context
import com.qiplat.cloud.protocol.IPE

/**
 * Created by Scave on 2024/12/4
 */
data class CloudContext @JvmOverloads constructor(
    val applicationContext: Context,
    val clientType: IPE.ClientType,
    val baseUrl: String,
    val deviceId: String,
    val userStore: UserStore = UserStore(applicationContext)
)
