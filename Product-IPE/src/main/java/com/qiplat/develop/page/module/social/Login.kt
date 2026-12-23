package com.qiplat.develop.page.module.social

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import com.qiplat.develop.R
import com.qiplat.develop.databinding.ActivityLoginBinding
import com.rapid.android.ui.app.RapidActivity
import com.rapid.util.android.ContextUtils

class Login : RapidActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val loginFragment = LoginFragment()
    private val registerFragment = RegisterFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        initialize(binding.root, R.string.title_login)
    }

    override fun initViews() {
        binding.loginSwitch.setOnClickListener {
            switchToLogin()
        }
        binding.registerSwitch.setOnClickListener {
            switchToRegister()
        }
        switchToLogin()
    }

    override fun mSetTitle(title: String?) {
        binding.topBarTitle.text = title
    }

    override fun mGetTitle(): String {
        return binding.topBarTitle.text.toString()
    }

    override fun mSetProgressVisibility(visibility: Boolean) {
        binding.topBarProgress.visibility = if (visibility) View.VISIBLE else View.GONE
    }

    override fun onBackPressed() {
        mFinish()
    }

    fun switchToLogin() {
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left)
        fragmentTransaction.replace(R.id.nav_fragment, loginFragment)
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.commit()

        binding.loginSwitch.setTextColor(ContextUtils.getColor(this, R.color.textColorPrimary))
        binding.registerSwitch.setTextColor(ContextUtils.getColor(this, R.color.textColorSecondary))
        binding.loginSwitch.typeface = Typeface.defaultFromStyle(Typeface.BOLD)
        binding.registerSwitch.typeface = Typeface.defaultFromStyle(Typeface.NORMAL)
        binding.topBarTitle.setText(R.string.title_login)
        binding.topBarTitleDesc.setText(R.string.title_login_desc)
    }

    private fun switchToRegister() {
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right)
        fragmentTransaction.replace(R.id.nav_fragment, registerFragment)
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.commit()

        binding.registerSwitch.setTextColor(ContextUtils.getColor(this, R.color.textColorPrimary))
        binding.loginSwitch.setTextColor(ContextUtils.getColor(this, R.color.textColorSecondary))
        binding.registerSwitch.typeface = Typeface.defaultFromStyle(Typeface.BOLD)
        binding.loginSwitch.typeface = Typeface.defaultFromStyle(Typeface.NORMAL)
        binding.topBarTitle.setText(R.string.title_register)
        binding.topBarTitleDesc.setText(R.string.title_register_desc)
    }
}