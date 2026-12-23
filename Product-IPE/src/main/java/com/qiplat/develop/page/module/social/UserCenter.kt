package com.qiplat.develop.page.module.social

import com.qiplat.cloud.service.CloudService
import com.qiplat.develop.R
import com.qiplat.develop.databinding.ActivityUserBinding
import com.qiplat.develop.page.getViewModel
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.android.ui.app.BindingBackActivity

class UserCenter: BindingBackActivity<ActivityUserBinding>() {
    private lateinit var viewModel: UserViewModel

    override fun getPageTitle(): String = getString(R.string.title_user_center)

    override fun initViews() {
        viewModel = getViewModel<UserViewModel>()
        withState(viewModel.userInfo) {
            binding.userNickname.text = it.nickname
            binding.userState.text = it.personalSignature
        }
        viewModel.refreshUserInfo()

        binding.userLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun showLogoutDialog() {
        QiBottomDialog.show(
            this,
            getString(R.string.text_tip),
            getString(R.string.dialog_content_logout),
            getString(R.string.dialog_button_ok)
        ) {
            getService(CloudService.KEY).logout()
            mFinish()
            toast(R.string.tip_logout_success)
        }
    }
}