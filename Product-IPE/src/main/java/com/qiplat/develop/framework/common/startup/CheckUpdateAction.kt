package com.qiplat.develop.framework.common.startup

import android.widget.Toast
import com.qiplat.develop.BuildConfig
import com.qiplat.develop.R
import com.qiplat.develop.framework.InternalActionKeys
import com.qiplat.develop.page.main.IPEMain
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.api.Platform
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.kotlin.runSafeUI
import com.rapid.framework.action.Action0
import com.rapid.util.android.ContentUtils
import com.rapid.util.android.DownloadUtils

class CheckUpdateAction : BaseObject(), Action0 {
    override fun perform() {
        CheckingAppUtil.checkUpdate(activity, object : CheckingAppUtil.CheckUpdateCallback {
            override fun onNewVersion(
                description: String,
                directDownload: Boolean,
                force: Boolean,
                downloadUrl: String?
            ) {
                runSafeUI(activity) {
                    val dialog = QiBottomDialog.make(activity)
                    dialog.setTitle(R.string.dialog_title_update)
                    dialog.setContent(description)
                    dialog.setCancelable(false)
                    if (directDownload) {
                        // 如果是直链下载，提供直接下载和浏览器下载
                        dialog.setPositiveButton(R.string.dialog_button_update_ok) {
                            DownloadUtils.download(applicationContext, downloadUrl,
                                "application/vnd.android.package-archive", BuildConfig.VERSION_NAME, description)
                        }
                        if (force) {
                            dialog.setNegativeButton(R.string.dialog_button_update_neg) {
                                ContentUtils.openBrowser(activity, downloadUrl)
                            }
                        } else {
                            dialog.setExtraButton(R.string.dialog_button_update_neg) {
                                ContentUtils.openBrowser(activity, downloadUrl)
                            }
                            dialog.setNegativeButton(R.string.dialog_button_cancel) {
                                dialog.dismiss()
                            }
                        }
                    } else {
                        // 非直链下载，只提供浏览器下载和退出选项
                        dialog.setPositiveButton(R.string.dialog_button_update_neg) {
                            ContentUtils.openBrowser(activity, downloadUrl)
                        }
                        if (force) {
                            dialog.setNegativeButton(R.string.dialog_button_update_exit) {
                                Platform.getFramework().performAction0(InternalActionKeys.EXIT_APP)
                            }
                        }
                    }
                }
            }

            override fun onNoUpdate() {
                if (activity !is IPEMain) {
                    runSafeUI(activity) {
                        Toast.makeText(activity, R.string.tip_newest_version, Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }
        })
    }
}