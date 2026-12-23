package com.qiplat.cloud.api

import com.qiplat.cloud.service.CloudContext
import okhttp3.OkHttpClient

class LicenseApi(
    context: CloudContext,
    httpClient: OkHttpClient,
) : CloudApi(context, httpClient) {

}