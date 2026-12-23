package com.qiplat.develop.broadcast

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import android.widget.Toast
import com.qiplat.develop.R
import com.qiplat.develop.page.module.setting.AppSettings
import com.qiplat.develop.page.main.IPEMain

class AppDesktopWidget : AppWidgetProvider() {

    override fun onReceive(context: Context?, intent: Intent?) {
        super.onReceive(context, intent)
    }

    @SuppressLint("RemoteViewLayout")
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        for (appWidgetId: Int in appWidgetIds) {
            // 定义部件
            val remoteViews = RemoteViews(context.packageName, R.layout.appwidget_main)
            // 添加监听事件
            remoteViews.setOnClickPendingIntent(
                R.id.menu_create,
                PendingIntent.getActivity(context, 0, Intent(context, IPEMain::class.java), 0))
            remoteViews.setOnClickPendingIntent(
                R.id.menu_setting,
                PendingIntent.getActivity(context, 0, Intent(context, AppSettings::class.java), 0))
            // 将布局应用到布局
            appWidgetManager.updateAppWidget(appWidgetId,
                remoteViews)
        }
//        Toast.makeText(context, "布局更新执行成功", Toast.LENGTH_SHORT).show()
    }

    /**
     * 每删除一次窗口小部件就调用一次
     */
    override fun onDeleted(context: Context?, appWidgetIds: IntArray?) {
        super.onDeleted(context, appWidgetIds)
        Toast.makeText(context, "删除成功", Toast.LENGTH_SHORT).show()
    }

    /**
     * 当该窗口小部件第一次添加到桌面时调用该方法
     */
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        Toast.makeText(context, "创建成功", Toast.LENGTH_SHORT).show()
    }

    /**
     * 当最后一个该窗口小部件删除时调用该方法
     */
    override fun onDisabled(context: Context?) {
        super.onDisabled(context)
        Toast.makeText(context, "桌面再无插件", Toast.LENGTH_SHORT).show()
    }

    /**
     * 当小部件大小改变时
     */
    override fun onAppWidgetOptionsChanged(
        context: Context?,
        appWidgetManager: AppWidgetManager?,
        appWidgetId: Int,
        newOptions: Bundle?,
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
    }

    /**
     * 当小部件从备份恢复时调用该方法
     */
    override fun onRestored(context: Context?, oldWidgetIds: IntArray?, newWidgetIds: IntArray?) {
        super.onRestored(context, oldWidgetIds, newWidgetIds)
    }
}