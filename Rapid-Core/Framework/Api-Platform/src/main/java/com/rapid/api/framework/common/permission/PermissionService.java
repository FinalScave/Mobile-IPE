package com.rapid.api.framework.common.permission;

import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.service.Service;
import com.rapid.internal.assembly.common.PermissionServiceAssembler;

import java.util.List;

/**
 * 权限功能服务
 */
@AssembleBy(PermissionServiceAssembler.class)
public interface PermissionService extends Service {
    /**
     * 判断是否获得指定权限
     * @param permission 权限
     */
    boolean hasPermission(String permission);

    /**
     * 请求权限
     */
    void requestPermissions(ResultCallback callback, String... permissions);

    /**
     * 是否有安装App权限
     */
    boolean hasInstallPackagePermission();

    /**
     * 是否有管理所有文件权限
     */
    boolean hasManageExternalStoragePermission();

    /**
     * 是否有悬浮窗权限
     */
    boolean hasSystemAlertWindowPermission();

    /**
     * 请求安装App权限
     */
    void requestInstallPackagePermission(ResultCallback callback);

    /**
     * 请求管理所有文件权限
     */
    void requestManageExternalStoragePermission(ResultCallback callback);

    /**
     * 请求悬浮窗权限并回调结果
     */
    void requestSystemAlertWindowPermission(ResultCallback callback);

    interface ResultCallback {
        void onResult(boolean allGranted, List<String> deniedList);
    }
}
