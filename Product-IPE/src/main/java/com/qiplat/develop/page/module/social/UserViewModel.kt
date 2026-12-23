package com.qiplat.develop.page.module.social

import com.qiplat.cloud.api.IamApi
import com.qiplat.cloud.api.dsl.defaultFailure
import com.qiplat.cloud.api.dsl.launch
import com.qiplat.cloud.protocol.IPE.UserInfoView
import com.qiplat.cloud.service.CloudService
import com.rapid.android.ui.lifecycle.LiveData
import com.rapid.android.ui.lifecycle.RapidViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class UserViewModel : RapidViewModel() {
    val userInfo: LiveData<UserInfoView> = LiveData.createNonNull(getService(CloudService.KEY).getCacheUserInfo())
    private val ioScope = CoroutineScope(Dispatchers.IO)

    fun refreshUserInfo() {
        launch(ioScope) {
            getService(CloudService.KEY).getApi(IamApi::class).getUserInfo()
        }.then {
            onSuccess {
                userInfo.value = it.data
            }
        }
    }
}