package com.qiplat.develop.page.module.social

import android.os.Bundle
import android.view.View
import android.widget.Toast
import cn.hutool.http.HttpStatus
import com.qiplat.cloud.api.IamApi
import com.qiplat.cloud.api.dsl.defaultFailure
import com.qiplat.cloud.api.dsl.launch
import com.qiplat.cloud.service.CloudService
import com.qiplat.develop.R
import com.qiplat.develop.databinding.FragmentLoginBinding
import com.rapid.android.ui.app.BindingFragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class LoginFragment: BindingFragment<FragmentLoginBinding>() {
    private val ioScope = CoroutineScope(Dispatchers.IO)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.loginSubmit.setOnClickListener {
            if (binding.loginAccount.text?.length !in 4 .. 16) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.text_login_account) + getString(R.string.text_login_input_format_error),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            if (binding.loginPassword.text?.length !in 6 .. 20) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.text_login_password) + getString(R.string.text_login_input_format_error),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            login()
        }
    }

    private fun login() {
        (activity as Login).mSetProgressVisibility(true)
        val account = binding.loginAccount.text.toString()
        val password = binding.loginPassword.text.toString()
        launch(ioScope) {
            getService(CloudService.KEY).getApi(IamApi::class)
                .login(account, password)
        }.then {
            defaultFailure(requireContext())
            onSuccess {
                Toast.makeText(requireContext(), it.getMessage(), Toast.LENGTH_SHORT).show()
                if (it.isHttpOk()) {
                    (activity as Login).mFinish()
                }
            }
            onFinally {
                (activity as Login).mSetProgressVisibility(false)
            }
        }
    }
}