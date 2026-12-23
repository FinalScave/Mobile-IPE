package com.qiplat.develop.page.main.bottom

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.fragment.app.FragmentTransaction
import com.qiplat.cloud.service.CloudService
import com.qiplat.cloud.service.LoginState
import com.rapid.api.framework.common.CommonServiceKeys
import com.qiplat.develop.AppConfig
import com.qiplat.develop.R
import com.qiplat.develop.databinding.FragmentMainBottomBarBinding
import com.rapid.android.ui.app.RapidActivity
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog
import com.qiplat.develop.page.main.bottom.menu.AppBarPopupMenu
import com.qiplat.develop.page.main.project.ProjectFragment
import com.qiplat.develop.page.module.program.ProgramManage
import com.qiplat.develop.page.module.setting.AppSettings
import com.qiplat.develop.page.module.social.Login
import com.qiplat.develop.page.module.social.UserCenter
import com.qiplat.open.ui.util.VibratorUtils
import com.rapid.android.ui.app.BindingFragment
import com.rapid.api.Platform

/**
 * 底部未登录操作栏
 * @author Tiecode Project Team
 * @date 2021/8/23
 */
class AppBarFragment : BindingFragment<FragmentMainBottomBarBinding>() {

    companion object {
        private const val TAG_PROJECT_FRAGMENT = "main_project_fragment"
    }

    private var fragmentTransaction: FragmentTransaction? = null
    private lateinit var activity: RapidActivity

    private lateinit var projectFragment: ProjectFragment

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initProjectFragment()
        activity = requireActivity() as RapidActivity
        activity.mSetTitle(getString(R.string.title_project))
        initViews(view)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (::projectFragment.isInitialized) {
            projectFragment.onActivityResult(requestCode, resultCode, data)
        }
    }

    fun getProjectFragment(): ProjectFragment {
        return projectFragment
    }

    private fun initProjectFragment() {
        val fragmentManager = requireActivity().supportFragmentManager
        val restoredFragment = fragmentManager.findFragmentByTag(TAG_PROJECT_FRAGMENT)
            ?: fragmentManager.findFragmentById(R.id.main_fragment)
        if (restoredFragment is ProjectFragment) {
            projectFragment = restoredFragment
            return
        }

        projectFragment = ProjectFragment()
        fragmentTransaction = fragmentManager.beginTransaction().apply {
            replace(R.id.main_fragment, projectFragment, TAG_PROJECT_FRAGMENT)
            commit()
        }
    }

    private fun initViews(view: View) {
        //创建工程
        binding.menuStart.setOnClickListener {
            showCreateProjectOptions()
        }
        //左边四个按钮
        binding.mainFragmentBottomAppBar.setOnMenuItemClickListener { item ->
            dispatchMenuClick(item)
            true
        }
    }

    private fun showCreateProjectOptions() {
        Platform.getProjectFramework().projectCreationOptions?.let {
            if (it.size == 1) {
                it[0].gotoCreateProject()
            } else {
                val dialog = QiBottomListDialog.make(activity)
                dialog.setTitle(R.string.dialog_title_create_option)
                dialog.setContentItems(it, { item -> item.name }) { _, _, position, _ ->
                    dialog.dismiss()
                    it[position].gotoCreateProject()
                }
            }
        }
    }

    private fun dispatchMenuClick(item: MenuItem) {
        when (item.itemId) {
            R.id.bar_compass -> {
                val compassView: View = binding.mainFragmentBottomAppBar.findViewById(R.id.bar_compass)
                val myPopupMenu = AppBarPopupMenu().build(activity, compassView)
                VibratorUtils.tap(requireContext())
                myPopupMenu.showMenu()
            }
            R.id.bar_setting -> {
                activity.mStartActivity(Intent(context, AppSettings::class.java))
            }
            R.id.bar_plugin -> {
                activity.mStartActivity(Intent(context, ProgramManage::class.java))
            }
            R.id.bar_help -> {
                getService(CommonServiceKeys.QUICK_PAGE).openBrowser(AppConfig.Web.URL_HELP)
            }
            R.id.bar_user -> {
                if (true) {
                    return
                }
                val loginState = getService(CloudService.KEY).getLoginState()
                if (loginState == LoginState.ACTIVE) {
                    activity.mStartActivity(Intent(context, UserCenter::class.java))
                } else {
                    if (loginState == LoginState.EXPIRED) {
                        Toast.makeText(activity.applicationContext, R.string.tip_login_expired, Toast.LENGTH_SHORT).show()
                    }
                    activity.mStartActivity(Intent(context, Login::class.java))
                }
            }
        }
    }
}
