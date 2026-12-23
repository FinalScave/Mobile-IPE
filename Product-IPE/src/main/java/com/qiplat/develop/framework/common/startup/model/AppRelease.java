package com.qiplat.develop.framework.common.startup.model;

import com.qiplat.develop.BuildConfig;

import cn.bmob.v3.BmobObject;

public class AppRelease extends BmobObject {
    private String versionName = "";
    private Long versionCode = 0L;
    private Integer variant = BuildConfig.APP_VARIANT;
    private String description = "";
    private String url = "";
    private Boolean directDownload = false;
    private Boolean force = false;

    public String getVersionName() {
        return versionName;
    }

    public void setVersionName(String versionName) {
        this.versionName = versionName;
    }

    public Long getVersionCode() {
        return versionCode;
    }

    public void setVersionCode(Long versionCode) {
        this.versionCode = versionCode;
    }

    public Integer getVariant() {
        return variant;
    }

    public void setVariant(Integer variant) {
        this.variant = variant;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Boolean getDirectDownload() {
        return directDownload;
    }

    public void setDirectDownload(Boolean directDownload) {
        this.directDownload = directDownload;
    }

    public Boolean getForce() {
        return force;
    }

    public void setForce(Boolean force) {
        this.force = force;
    }
}
