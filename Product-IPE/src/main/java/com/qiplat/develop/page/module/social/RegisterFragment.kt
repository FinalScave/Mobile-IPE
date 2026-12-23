package com.qiplat.develop.page.module.social

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.CountDownTimer
import android.text.InputType
import android.view.View
import android.widget.Toast
import cn.hutool.http.HttpStatus
import com.qiplat.cloud.protocol.IPE
import com.qiplat.cloud.protocol.IPE.UserGender
import com.qiplat.cloud.api.IamApi
import com.qiplat.cloud.api.dsl.defaultFailure
import com.qiplat.cloud.api.dsl.defaultSuccess
import com.qiplat.cloud.api.dsl.launch
import com.qiplat.cloud.service.CloudService
import com.qiplat.develop.R
import com.qiplat.develop.databinding.FragmentRegisterBinding
import com.rapid.android.ui.app.BindingFragment
import com.rapid.android.ui.widget.input.RapidFormView.OnCollectFormInputListener
import com.rapid.framework.data.form.Form
import com.rapid.framework.data.form.FormInput
import com.rapid.framework.data.form.FormInput.Kind
import com.rapid.framework.data.form.PasswordFormInput
import com.rapid.framework.data.form.TypedFormInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import java.util.regex.Pattern

class RegisterFragment: BindingFragment<FragmentRegisterBinding>() {
    companion object {
        private const val REGEX_EMAIL =
            "(?:[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)])"
    }
    private val ioScope = CoroutineScope(Dispatchers.IO)
    private lateinit var messageForm: Form
    private var captchaCountDownTimer: CountDownTimer? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fillRegisterForm()

        binding.registerGetCaptcha.setOnClickListener {
            binding.registerInputArea.collectUserInput(object :OnCollectFormInputListener {
                override fun onValidatePass() {
                    val mail = messageForm.getInput("userMail").stringValue
                    getCaptcha(mail)
                }

                override fun onValidateError(message: String?) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            })
        }

        binding.registerSubmit.setOnClickListener {
            binding.registerInputArea.collectUserInput(object :OnCollectFormInputListener {
                override fun onValidatePass() {
                    registerNewUser()
                }

                override fun onValidateError(message: String?) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        captchaCountDownTimer?.cancel()
    }

    private fun getCaptcha(mail: String) {
        (activity as Login).mSetProgressVisibility(true)
        launch(ioScope) {
            getService(CloudService.KEY).getApi(IamApi::class)
                .getCaptcha("", mail, IPE.CaptchaType.REGISTER)
        }.then {
            defaultFailure(requireContext())
            defaultSuccess(requireContext())
            onFinally {
                (activity as Login).mSetProgressVisibility(false)
                startCaptchaTimeCountdown()
            }
        }
    }

    private fun registerNewUser() {
        (activity as Login).mSetProgressVisibility(true)
        launch(ioScope) {
            val username = messageForm.getInput("userAccount").stringValue
            //val nickname = messageForm.getInput("userNickname").stringValue
            //val gender = getGender(messageForm.getInput("userGender").stringValue)
            val password = messageForm.getInput("userPassword").stringValue
            val mail = messageForm.getInput("userMail").stringValue
            val captcha = binding.registerCaptchaInput.text.toString()
            getService(CloudService.KEY).getApi(IamApi::class)
                .register(username, password, mail, captcha)
        }.then {
            defaultFailure(requireContext())
            onSuccess {
                Toast.makeText(requireContext(), it.getMessage(), Toast.LENGTH_SHORT).show()
                if (it.isHttpOk()) {
                    (activity as Login).switchToLogin()
                }
            }
            onFinally {
                (activity as Login).mSetProgressVisibility(false)
            }
        }
    }

    private fun startCaptchaTimeCountdown() {
        binding.registerGetCaptcha.visibility = View.GONE
        binding.registerGetCaptchaText.visibility = View.VISIBLE
        val captchaCountDownTimer = object : CountDownTimer(60_000, 1000) {
            @SuppressLint("SetTextI18n")
            override fun onTick(millisUntilFinished: Long) {
                binding.registerGetCaptchaText.text = "${(millisUntilFinished / 1000)}秒"
            }
            override fun onFinish() {
                binding.registerGetCaptcha.visibility = View.VISIBLE
                binding.registerGetCaptchaText.visibility = View.GONE
            }
        }
        captchaCountDownTimer.start()
        this.captchaCountDownTimer = captchaCountDownTimer
    }

    private fun fillRegisterForm() {
        messageForm = Form()
        // 账号
        messageForm.addInput(
            FormInput(
            "userAccount",
            getString(R.string.text_login_account),
            getString(R.string.text_login_account_desc)
        ).apply {
            setValidator {
                return@setValidator if (it.stringValue.length in 4..16) {
                    null
                } else getString(R.string.text_login_account) + getString(R.string.text_login_input_format_error)
            }
        })
        // 昵称
        /*messageForm.addInput(
            FormInput(
            "userNickname",
            getString(R.string.text_login_nickname),
            getString(R.string.text_login_nickname_desc)
        ).apply {
            setValidator {
                return@setValidator if (it.stringValue.length in 2..20) {
                    null
                } else getString(R.string.text_login_nickname) + getString(R.string.text_login_input_format_error)
            }
        })*/
        // 性别
        /*messageForm.addInput(
            OptionFormInput(
                "userGender",
                getString(R.string.text_login_gender),
                getString(R.string.text_login_gender),
                arrayOf(
                    FormInput(
                        FormInput.Kind.STRING,
                        "male",
                        getString(R.string.text_login_gender_male),
                        getString(R.string.text_login_gender_male),
                        "Male"
                    ),
                    FormInput(
                        FormInput.Kind.STRING,
                        "female",
                        getString(R.string.text_login_gender_female),
                        getString(R.string.text_login_gender_female),
                        "Female"
                    ),
                    FormInput(
                        FormInput.Kind.STRING,
                        "private",
                        getString(R.string.text_login_gender_private),
                        getString(R.string.text_login_gender_private),
                        "Private"
                    )
                )
            )
        )*/
        // 密码
        messageForm.addInput(PasswordFormInput(
            "userPassword",
            getString(R.string.text_login_password),
            getString(R.string.text_login_password_desc)
        ).apply {
            setValidator {
                return@setValidator if (it.stringValue.length in 6..20) {
                    null
                } else getString(R.string.text_login_password) + getString(R.string.text_login_input_format_error)
            }
        })
        messageForm.addInput(PasswordFormInput(
            "userPassword2",
            getString(R.string.text_login_password2),
            getString(R.string.text_login_password_desc2)
        ).apply {
            setValidator {
                return@setValidator if (it.stringValue?.contentEquals(messageForm.getInput("userPassword").stringValue) == true) {
                    null
                } else getString(R.string.text_login_password_different)
            }
        })
        // 邮箱
        messageForm.addInput(TypedFormInput(
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
            Kind.STRING,
            "userMail",
            getString(R.string.text_login_email),
            getString(R.string.text_login_email_desc)
        ).apply {
            setValidator {
                return@setValidator if (Pattern.matches(REGEX_EMAIL, it.stringValue)) {
                    null
                } else getString(R.string.text_login_captcha_desc)
            }
        })
        binding.registerInputArea.setForm(messageForm)
    }

    private fun getGender(genderString: String): UserGender {
        return when (genderString) {
            "Male" -> UserGender.MALE
            "Female" -> UserGender.FEMALE
            else -> UserGender.UNRECOGNIZED
        }
    }
}