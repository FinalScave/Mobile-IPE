package com.qiplat.develop.framework.common.startup.model;

import com.qiplat.develop.BuildConfig;

import cn.bmob.v3.BmobObject;

/**
 * 用户许可，内测还是公测
 */
public class UserLicense extends BmobObject {
    private String deviceId;
    private Integer variant = BuildConfig.APP_VARIANT_ALPHA;
    private String name;
    private String contact;
    private String reason;
    private Boolean permitted = false;

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Integer getVariant() {
        return variant;
    }

    public void setVariant(Integer variant) {
        this.variant = variant;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Boolean getPermitted() {
        return permitted;
    }

    public void setPermitted(Boolean permitted) {
        this.permitted = permitted;
    }
}
