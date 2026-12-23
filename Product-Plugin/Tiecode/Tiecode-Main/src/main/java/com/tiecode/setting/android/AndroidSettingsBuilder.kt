package com.tiecode.setting.android

import android.widget.Toast
import cn.tiecode.android.util.NDKInstaller
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.qiplat.open.ui.widget.dialog.QiLoadingDialog
import com.rapid.api.Platform
import com.rapid.api.component.page.setting.SettingsPage
import com.rapid.api.component.widget.item.ISettingGroupView
import com.rapid.api.component.widget.item.ITextArrowItemView
import com.rapid.api.ext.file.FileSuffixes
import com.rapid.api.framework.common.setting.AsSubSettingsInfo
import com.rapid.api.framework.common.setting.BaseSettingsBuilder
import com.tiecode.setting.TiecodeSettingsBuilder

class AndroidSettingsBuilder : BaseSettingsBuilder() {
    companion object {
        const val ID = "TiecodeAndroid"
        const val KEY_D8_ENABLED = "TIEAPP_D8_ENABLED"
        const val KEY_OPTIMIZE_ENABLED = "TIEAPP_OPTIMIZE_ENABLED"
        const val KEY_MANIFEST_MERGER = "KEY_MANIFEST_MERGER"
        const val KEY_FILTER_TIEAPP_ENABLED = "FILTER_TIEAPP_ENABLED"
        const val KEY_SIGNING_CONFIG = "TIEAPP_SIGNING_CONFIG"
        const val KEY_SIGNING_CERT_PATH = "TIEAPP_SIGNING_CERT_PATH"
        const val KEY_SIGNING_V2_ENABLED = "TIEAPP_SIGNING_V2_ENABLED"
        private const val REQUEST_SELECT_CERT = 10
        private const val REQUEST_SELECT_NDK = 11
    }

    private var signingKeyItem: ITextArrowItemView? = null
    private var ndkConfigItem: ITextArrowItemView? = null

    override fun getParentId(): String = TiecodeSettingsBuilder.ID

    override fun getId(): String = ID

    override fun getAsSubSettingsInfo(): AsSubSettingsInfo {
        return AsSubSettingsInfo(
            "平台编译配置",
            "安卓编译配置",
            "安卓编译相关的配置"
        )
    }

    override fun build(page: SettingsPage) {
        val compilationGroup: ISettingGroupView = page.getOrAddSettingGroup("编译配置")
        //D8编译器
        compilationGroup.addSwitchItem(
            "使用D8编译器",
            "使用D8编译器生成DEX文件",
            KEY_D8_ENABLED,
            sharedPreferences.getBoolean(
                KEY_D8_ENABLED,
                true
            )
        )
        //结绳编译器编译优化
        compilationGroup.addSwitchItem(
            "编译优化",
            "开启编译优化，将对代码进行压缩",
            KEY_OPTIMIZE_ENABLED,
            sharedPreferences.getBoolean(
                KEY_OPTIMIZE_ENABLED,
                false
            )
        )
        //Android配置清单合并
        compilationGroup.addSwitchItem(
            "合并清单",
            "开启后，将自动合并所依赖的AAR提供的清单文件",
            KEY_MANIFEST_MERGER,
            sharedPreferences.getBoolean(
                KEY_MANIFEST_MERGER,
                true
            )
        )
        //NDK
        val activity = Platform.getActivity()
        this.ndkConfigItem = if (NDKInstaller.isNDKInstalled(activity)) {
            compilationGroup.addArrowItem("卸载NDK", "卸载已安装NDK", "") {
                uninstallNDK()
            }
        } else {
            compilationGroup.addArrowItem("安装NDK", "安装NDK以获得Native构建支持", "") {
                openSelectorForSelectingNDK()
            }
        }
        //签名相关
        val signingGroup: ISettingGroupView = page.getOrAddSettingGroup("签名配置")
        signingGroup.addSwitchItem(
            "使用V2&V3签名",
            "签名时使用V2&V3签名",
            KEY_SIGNING_V2_ENABLED,
            sharedPreferences.getBoolean(
                KEY_SIGNING_V2_ENABLED,
                false
            )
        )
        signingGroup.addArrowItem("创建签名证书", "创建个人应用签名证书", "") {
            startPluginPage(CreateKeyPage::class.java)
        }
        val signingKeyPath = sharedPreferences.getString(KEY_SIGNING_CERT_PATH) ?: "默认证书"
        this.signingKeyItem = signingGroup.addArrowItem("签名证书", signingKeyPath, "") {
            openFileSelector(FileSuffixes.CERTS) {
                handleCertSelected(it)
            }
        }
        //日志相关
        val loggingGroup = page.getOrAddSettingGroup("日志相关")
        loggingGroup.addSwitchItem(
            "App日志过滤",
            "仅显示TieApp标签的日志信息",
            KEY_FILTER_TIEAPP_ENABLED,
            sharedPreferences.getBoolean(
                KEY_FILTER_TIEAPP_ENABLED,
                true
            )
        )
    }

    private fun handleCertSelected(path: String) {
        signingKeyItem!!.description = path
        val dialog = KeyInfoDialog(activity, path)
        dialog.setCancelable(false)
        dialog.show()
    }

    override fun dispose() {
        this.ndkConfigItem = null
        this.signingKeyItem = null
    }

    private fun openSelectorForSelectingNDK() {
        openFileSelector(arrayOf("gz")) {
            installNDK(it)
        }
    }

    private fun installNDK(ndkPath: String) {
        val activity = getActivity()
        val dialog = QiLoadingDialog.make(activity)
        dialog.setTitle("安装中...")
        dialog.setCancelable(false)
        NDKInstaller.installNDK(activity, ndkPath, object : NDKInstaller.OnNDKInstallListener {
            override fun onNext(entryName: String) {
                activity.runOnUiThread {
                    dialog.setTipText("正在链接: $entryName")
                }
            }

            override fun onSuccess() {
                activity.runOnUiThread {
                    Toast.makeText(activity, "安装成功！", Toast.LENGTH_SHORT).show()
                    ndkConfigItem?.run {
                        title = "卸载NDK"
                        description = "卸载已安装NDK"
                        setClick {
                            uninstallNDK()
                        }
                    }
                    dialog.dismiss()
                }
            }

            override fun onFailure(error: Throwable?) {
                activity.runOnUiThread {
                    Toast.makeText(activity, "安装失败！", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        })
    }

    private fun uninstallNDK() {
        val dialog = QiBottomDialog.make(getActivity())
        dialog.setTitle("提示")
        dialog.setContent("确认卸载已安装NDK？")
        dialog.setPositiveButton("确定") {
            val activity = getActivity()
            val loadingDialog = QiLoadingDialog.make(activity)
            loadingDialog.setTitle("卸载中...")
            loadingDialog.setTipText("正在卸载，请耐心等待...")
            loadingDialog.setCancelable(false)
            NDKInstaller.uninstallNDK(activity) {
                activity.runOnUiThread {
                    Toast.makeText(activity, "卸载完毕！", Toast.LENGTH_SHORT).show()
                    ndkConfigItem?.run {
                        title = "安装NDK"
                        description = "安装NDK以获得Native构建支持"
                        setClick {
                            openSelectorForSelectingNDK()
                        }
                    }
                    loadingDialog.dismiss()
                }
            }
            dialog.dismiss()
        }
    }
}