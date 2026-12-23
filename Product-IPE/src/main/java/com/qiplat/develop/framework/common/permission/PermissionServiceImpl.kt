package com.qiplat.develop.framework.common.permission

import android.Manifest
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentActivity
import com.permissionx.guolindev.PermissionX
import com.rapid.api.Platform
import com.rapid.api.framework.common.permission.PermissionService
import com.rapid.framework.service.AbstractService

class PermissionServiceImpl: AbstractService(), PermissionService {

    override fun hasPermission(permission: String): Boolean {
        return PermissionX.isGranted(Platform.getActivity(), permission)
    }

    override fun requestPermissions(
        callback: PermissionService.ResultCallback,
        vararg permissions: String
    ) {
        val mediator = PermissionX.init(Platform.getActivity() as FragmentActivity)
        val builder = mediator.permissions(*permissions)
        builder.request { allGranted, _, deniedList ->
            callback.onResult(allGranted, deniedList)
        }
    }

    override fun hasInstallPackagePermission(): Boolean {
        return hasPermission(Manifest.permission.INSTALL_PACKAGES)
    }

    override fun hasManageExternalStoragePermission(): Boolean {
        return hasPermission(Manifest.permission.MANAGE_EXTERNAL_STORAGE)
    }

    override fun hasSystemAlertWindowPermission(): Boolean {
        return hasPermission(Manifest.permission.SYSTEM_ALERT_WINDOW)
    }

    override fun requestInstallPackagePermission(callback: PermissionService.ResultCallback?) {
        val mediator = PermissionX.init(Platform.getActivity() as AppCompatActivity)
        val builder = mediator.permissions(Manifest.permission.INSTALL_PACKAGES)
        builder.onExplainRequestReason { scope, deniedList, beforeRequest ->
            scope.showRequestReasonDialog(
                deniedList,
                "书契需要申请安装应用权限，否则无法安装应用",
                "同意", "拒绝"
            )
        }
        builder.request { allGranted, _, deniedList ->
            callback?.onResult(allGranted, deniedList)
        }
    }

    override fun requestManageExternalStoragePermission(callback: PermissionService.ResultCallback?) {
        val mediator = PermissionX.init(Platform.getActivity() as AppCompatActivity)
        val builder = mediator.permissions(Manifest.permission.MANAGE_EXTERNAL_STORAGE)
        builder.onExplainRequestReason { scope, deniedList, beforeRequest ->
            scope.showRequestReasonDialog(
                deniedList,
                "书契需要申请管理外部文件权限，否则无法访问存储卡外部目录",
                "同意", "拒绝"
            )
        }
        builder.request { allGranted, _, deniedList ->
            callback?.onResult(allGranted, deniedList)
        }
    }

    override fun requestSystemAlertWindowPermission(callback: PermissionService.ResultCallback?) {
        val mediator = PermissionX.init(Platform.getActivity() as AppCompatActivity)
        val builder = mediator.permissions(Manifest.permission.SYSTEM_ALERT_WINDOW)
        builder.onExplainRequestReason { scope, deniedList, beforeRequest ->
            scope.showRequestReasonDialog(
                deniedList,
                "书契需要申请悬浮窗权限，否则无法在书契中打开悬浮窗",
                "同意", "拒绝"
            )
        }
        builder.request { allGranted, _, deniedList ->
            callback?.onResult(allGranted, deniedList)
        }
    }

}