package com.rapid.android.ui.widget.bar

import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.util.DensityUtils
import com.qiplat.open.ui.widget.menu.QiPopupMenu
import com.rapid.android.ui.R
import com.rapid.android.ui.widget.menu.MenuItem
import com.rapid.api.Platform
import com.rapid.api.component.page.side.ToolPageMenuRegistry
import com.rapid.framework.action.menu.MenuAction
import com.rapid.framework.data.DataHolder
import com.rapid.util.android.ContextUtils

class ToolPageTitleBar @JvmOverloads constructor(
    private val context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : FrameLayout(context, attrs, defStyle) {
    private val titleView: TextView
    private val menuRootView: LinearLayoutCompat
    private val menuDotView: ImageView
    private var popupMenu: QiPopupMenu? = null
    private val menuViewWidth: Int

    init {
        inflate(context, R.layout.widget_toolpage_title_bar, this)
        this.titleView = findViewById(R.id.toolpage_title)
        this.menuRootView = findViewById(R.id.toolpage_menu_root)
        this.menuDotView = findViewById(R.id.toolpage_menu_dots)
        this.menuViewWidth = DensityUtils.dipToPx(context, 40f)

        menuDotView.setOnClickListener {
            popupMenu?.show()
        }

        attrs?.apply {
            val typeArray =
                context.obtainStyledAttributes(this, R.styleable.ToolPageTitleBar)
            val title = typeArray.getString(R.styleable.ToolPageTitleBar_toolPage_title)
            title?.let {
                titleView.text = it
            }
            typeArray.recycle()
        }
    }

    fun setTitle(title: String?) {
        titleView.text = title
    }

    fun setTitle(@StringRes resId: Int) {
        titleView.setText(resId)
    }

    fun setMenuActions(menuRegistry: ToolPageMenuRegistry?) {
        menuRootView.removeAllViews()
        hideMenuDot()
        popupMenu = null
        val menuActions = menuRegistry?.all
        if (menuActions.isNullOrEmpty()) {
            return
        } else {
            var maxDisplayCount = 3
            if (menuRegistry.showAsActionKind == ToolPageMenuRegistry.ShowAsActionKind.NEVER) {
                maxDisplayCount = 0
            }
            val extraMenuActions = ArrayList<MenuAction<DataHolder>>()
            menuActions.forEachIndexed { index, menuAction ->
                if (index < maxDisplayCount) {
                    addDirectMenuView(menuAction)
                } else {
                    extraMenuActions.add(menuAction)
                }
            }
            if (extraMenuActions.isNotEmpty()) {
                showMenuDot()
                if (popupMenu == null) {
                    popupMenu = QiPopupMenu(
                        context
                    ).apply {
                        atView(menuDotView)
                    }
                }
                popupMenu?.apply {
                    this.setItems(MenuItem.fromActions(extraMenuActions))
                    this.setOnMenuItemClickListener {
                        val menuAction =
                            extraMenuActions.firstOrNull { action -> it.id == action.id }
                        menuAction?.perform(Platform.getFramework().dataHolder)
                    }
                }
            }
        }
    }

    private fun addDirectMenuView(menuAction: MenuAction<DataHolder>) {
        val menuView: View
        val icon = menuAction.icon
        if (icon != null) {
            val imageView = AppCompatImageView(context)
            imageView.setImageDrawable(icon)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                imageView.tooltipText = menuAction.title
            }
            val padding = DensityUtils.dipToPx(context, 10f)
            imageView.setPadding(padding, padding, padding, padding)
            menuView = imageView
            val params = LinearLayoutCompat.LayoutParams(menuViewWidth, menuViewWidth)
            menuRootView.addView(menuView, params)
        } else {
            val textView = AppCompatTextView(context)
            val padding = DensityUtils.dipToPx(context, 10f)
            textView.setPadding(padding, 0, padding, 0)
            textView.text = menuAction.title
            textView.textSize = 14f
            textView.gravity = Gravity.CENTER
            menuView = textView
            menuRootView.addView(menuView)
        }
        ContextUtils.setBackgroundAttr(
            menuView,
            android.R.attr.selectableItemBackgroundBorderless
        )
        menuView.setOnClickListener {
            menuAction.perform(Platform.getFramework().dataHolder)
        }
    }

    private fun hideMenuDot() {
        menuDotView.visibility = GONE
    }

    private fun showMenuDot() {
        menuDotView.visibility = VISIBLE
    }
}
