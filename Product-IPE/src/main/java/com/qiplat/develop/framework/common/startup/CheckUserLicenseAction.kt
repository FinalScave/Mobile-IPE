package com.qiplat.develop.framework.common.startup

import android.widget.Toast
import com.qiplat.develop.R
import com.qiplat.develop.framework.ExtObject
import com.qiplat.develop.framework.InternalActionKeys
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.android.ui.widget.dialog.BottomFormDialog
import com.rapid.api.Platform
import com.rapid.framework.action.Action0
import com.rapid.framework.data.form.Form
import com.rapid.framework.data.form.FormInput

class CheckUserLicenseAction : ExtObject(), Action0 {
    override fun perform() {
        CheckingAppUtil.checkUserLicense(activity, object : CheckingAppUtil.CheckUserLicenseCallback {
            override fun onPass() {

            }

            override fun onConfirming() {
                val dialog = QiBottomDialog.make(activity)
                dialog.setTitle(R.string.dialog_title_user_license)
                dialog.setContent(R.string.dialog_content_user_license_confirming)
                dialog.setCancelable(false)
                dialog.setPositiveButton(R.string.dialog_button_ok) {
                    Platform.getFramework().performAction0(InternalActionKeys.EXIT_APP)
                }
                dialog.setNegativeButton(R.string.dialog_button_update_exit) {
                    Platform.getFramework().performAction0(InternalActionKeys.EXIT_APP)
                }
            }

            override fun onNoLicense() {
                val dialog = QiBottomDialog.make(activity)
                dialog.setTitle(R.string.dialog_title_user_license)
                dialog.setContent(R.string.dialog_content_user_license)
                dialog.setCancelable(false)
                dialog.setPositiveButton(R.string.dialog_button_user_license_apply) {
                    showApplyLicenseDialog()
                }
                dialog.setNegativeButton(R.string.dialog_button_update_exit) {
                    Platform.getFramework().performAction0(InternalActionKeys.EXIT_APP)
                }
            }
        })
    }

    private fun showApplyLicenseDialog() {
        val dialog = BottomFormDialog(activity)
        dialog.setCancelable(false)
        dialog.setTitle(R.string.dialog_title_apply_user_license)
        dialog.setForm(Form().apply {
            val nameInput = FormInput(
                "name",
                getString(R.string.dialog_hint_name_apply_user_license),
                ""
            )
            val contactInput = FormInput(
                "contact",
                getString(R.string.dialog_hint_contact_apply_user_license),
                ""
            )
            val reasonInput = FormInput(
                "reason",
                getString(R.string.dialog_hint_reason_apply_user_license),
                ""
            )
            reasonInput.large = true
            addInput(nameInput)
            addInput(contactInput)
            addInput(reasonInput)
        })
        dialog.setPositiveButton(R.string.dialog_button_ok, object : BottomFormDialog.OnCommitListener {
            override fun onCommit(form: Form) {
                applyUserLicense(
                    form.getInput("name").stringValue,
                    form.getInput("contact").stringValue,
                    form.getInput("reason").stringValue
                )
            }
        })
    }

    private fun applyUserLicense(name: String, contact: String, reason: String) {
        Toast.makeText(activity, R.string.tip_user_license_apply_failed, Toast.LENGTH_SHORT).show()
    }
}