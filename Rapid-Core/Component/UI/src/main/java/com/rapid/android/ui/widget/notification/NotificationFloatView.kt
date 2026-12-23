package com.rapid.android.ui.widget.notification

import android.content.Context
import android.util.AttributeSet
import com.qiplat.open.ui.widget.notification.QiNotificationFloatView
import com.rapid.framework.data.notification.Notification
import com.rapid.framework.data.notification.NotificationLevel

class NotificationFloatView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): QiNotificationFloatView(context, attrs, defStyleAttr) {

    fun fire(level: NotificationLevel, notification: Notification) {
        val qiLevel = NotificationUtil.rapidLevelToQiLevel(level)
        val qiNoty = NotificationUtil.rapidNotyToQiNoty(notification)
        super.fire(qiLevel, qiNoty)
    }

}