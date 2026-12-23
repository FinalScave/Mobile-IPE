package com.qiplat.develop.page.main.bottom.menu

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.content.Intent
import android.view.Gravity
import android.view.View
import androidx.annotation.IdRes
import androidx.appcompat.app.AppCompatActivity
import com.qiplat.develop.AppConfig
import com.qiplat.develop.R
import com.qiplat.open.ui.module.image.QiImageView
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.widget.item.menu.large.LargeMenuItemView
import com.qiplat.open.ui.widget.menu.AbstractQiBlurPopWindow
import com.qiplat.develop.page.main.IPEMain
import com.qiplat.develop.page.module.browser.Browser
import com.qiplat.develop.page.module.file.FileSelect
import com.rapid.api.ext.file.FileSuffixes
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.intent.IntentKeys
import com.rapid.api.framework.common.intent.RequestCode
import com.rapid.framework.Rapid
import com.qiplat.open.ui.util.DensityUtils
import com.rapid.util.android.PopupMenuAnimation
import com.qiplat.open.ui.util.VibratorUtils

/**
 * 非联网栏的高斯模糊菜单
 * @author Tiecode Project Team
 */
class AppBarPopupMenu : AbstractQiBlurPopWindow() {

    private lateinit var closeViewTouch: QiLinearLayout
    private lateinit var closeView: QiImageView

    private lateinit var itemWebLarge: LargeMenuItemView
    private lateinit var itemPluginImportLarge: LargeMenuItemView
    private lateinit var itemProjectImportLarge: LargeMenuItemView
    private lateinit var itemDonateLarge: LargeMenuItemView

    private lateinit var size: PopupMenuAnimation.Size

    override fun build(activity: AppCompatActivity, startView: View): AbstractQiBlurPopWindow {
        super.build(activity, startView)
        this.initialize(R.layout.local_main_bar_menu_popup, R.id.menu_container)
        this.size = PopupMenuAnimation.getSize(activity)
        return this
    }


    override fun initOnClick(@IdRes rootId: Int) {
        super.initOnClick(rootId)
        closeView = view.findViewById(R.id.menu_close)
        closeViewTouch = view.findViewById(R.id.menu_close_touch)
        itemWebLarge = view.findViewById(R.id.menu_web)
        itemPluginImportLarge = view.findViewById(R.id.menu_plugin_import)
        itemProjectImportLarge = view.findViewById(R.id.menu_project_import)
        itemDonateLarge = view.findViewById(R.id.menu_donate)
        // 安装插件
        itemPluginImportLarge.setClick {
            dismissMenu()
            VibratorUtils.tick(activity)
            (activity as IPEMain)
                .mStartActivityForResult(
                    Intent(activity, FileSelect::class.java).also {
                        it.putExtra(
                            IntentKeys.FILE_SELECTION_FILTER_SUFFIX,
                            arrayOf(FileSuffixes.PROGRAM_PACKAGE)
                        )
                    },
                    RequestCode.SELECT_PLUGIN_INSTALL,
                )
        }
        // 官方网站
        itemWebLarge.setClick {
            dismissMenu()
            Rapid.getInstance()
                .getService(CommonServiceKeys.QUICK_PAGE)
                .openBrowser(AppConfig.Web.URL_OFFICIAL)
        }
        // 导入工程
        itemProjectImportLarge.setClick {
            VibratorUtils.tick(activity)
            dismissMenu()
            val intent = Intent(activity, FileSelect::class.java)
            intent.putExtra(
                IntentKeys.FILE_SELECTION_FILTER_SUFFIX,
                arrayOf(FileSuffixes.SOURCE_ZIP, AppConfig.Feature.SUFFIX_SOURCE_ZIP)
            )
            (activity as IPEMain).mStartActivityForResult(
                intent,
                RequestCode.SELECT_PROJECT_IMPORT
            )
        }
        // 捐赠
        itemDonateLarge.setClick {
            VibratorUtils.tick(activity)
            dismissMenu()
            val intent = Intent(activity, Browser::class.java).run {
                putExtra(IntentKeys.WEB_URL, "https://afdian.com/a/qiplat")
            }
            (activity as IPEMain).mStartActivity(intent)
        }
        closeViewTouch.setOnClickListener { this.dismissMenu() }
    }

    override fun showMenu() {
        if (applyBlur()) {
            PopupMenuAnimation.myRotation(300, -270f, startView, closeView)
            PopupMenuAnimation.showCircleAnimation(
                80,
                0,
                size.height - DensityUtils.dipToPx(activity, 25F),
                object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        PopupMenuAnimation.myMenuBloomUp(
                            itemDonateLarge,
                            itemProjectImportLarge,
                            itemPluginImportLarge,
                            itemWebLarge
                        )
                    }
                },
                rootView
            )
            showAtLocation(startView, Gravity.BOTTOM, 0, 0)
        }
    }

    override fun dismissMenu() {
        PopupMenuAnimation.myRotation(500, 0f, startView, closeView)
        PopupMenuAnimation.closeCircleAnimation(
            400,
            0,
            size.height - DensityUtils.dipToPx(activity, 25F),
            object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    dismiss()
                }
            },
            rootView
        )
    }

}