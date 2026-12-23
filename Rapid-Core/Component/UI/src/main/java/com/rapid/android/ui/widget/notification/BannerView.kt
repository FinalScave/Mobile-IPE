package com.rapid.android.ui.widget.notification

import android.content.Context
import android.util.AttributeSet
import com.qiplat.open.ui.widget.notification.QiBannerView
import com.rapid.framework.data.notification.Banner
import com.rapid.framework.data.notification.NotificationLevel

class BannerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): QiBannerView(context, attrs, defStyleAttr) {

    fun show(level: NotificationLevel, banner: Banner) {
        val qiLevel = NotificationUtil.rapidLevelToQiLevel(level)
        val qiBanner = NotificationUtil.rapidBannerToQiBanner(banner)
        super.show(qiLevel, qiBanner)
    }

}