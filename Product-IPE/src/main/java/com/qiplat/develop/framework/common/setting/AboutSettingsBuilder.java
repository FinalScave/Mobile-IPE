package com.qiplat.develop.framework.common.setting;

import com.qiplat.develop.R;
import com.rapid.api.component.page.setting.SettingsPage;
import com.rapid.api.component.widget.item.ISettingGroupView;
import com.rapid.api.component.widget.item.ITextArrowItemView;
import com.rapid.api.framework.common.setting.AsSubSettingsInfo;
import com.rapid.util.android.LocaleUtils;

import java.lang.ref.WeakReference;

public class AboutSettingsBuilder extends InternalBaseSettingsBuilder {
    private WeakReference<ITextArrowItemView> openSourceItem;
    private WeakReference<ITextArrowItemView> userAgreementsItem;
    private WeakReference<ITextArrowItemView> userPrivacyItem;
    private WeakReference<ITextArrowItemView> aboutUsItem;
    private WeakReference<ITextArrowItemView> thanksItem;

    @Override
    public String getParentId() {
        return ID_ROOT;
    }

    @Override
    public String getId() {
        return ID_ABOUT;
    }

    @Override
    public AsSubSettingsInfo getAsSubSettingsInfo() {
        return new AsSubSettingsInfo(
                getApplicationContext(),
                R.string.setting_group_platform,
                R.string.item_about,
                R.string.item_about_desc
        );
    }

    @Override
    public void build(SettingsPage settingsPage) {
        ISettingGroupView aboutGroup =
                settingsPage.getOrAddSettingGroup(getApplicationContext(), R.string.item_about);
        // 开源相关
        ITextArrowItemView openSourceItemView = aboutGroup.addArrowItem(
                getString(R.string.item_about_open_source),
                getString(R.string.item_about_open_source_desc),
                v -> {
                    openBrowserByAssetsFile(getLocalUrl("openSource"));
                }
        );
        this.openSourceItem = new WeakReference<>(openSourceItemView);
        // 用户协议
        ITextArrowItemView userAgreementsItemView = aboutGroup.addArrowItem(
                getString(R.string.item_about_user_schema),
                getString(R.string.item_about_user_schema_desc),
                v -> {
                    openBrowserByAssetsFile(getLocalUrl("userSchema"));
                }
        );
        this.userAgreementsItem = new WeakReference<>(userAgreementsItemView);
        // 隐私政策
        ITextArrowItemView userPrivacyItemView = aboutGroup.addArrowItem(
                getString(R.string.item_about_user_privacy),
                getString(R.string.item_about_user_privacy_desc),
                v -> {
                    openBrowserByAssetsFile(getLocalUrl("userPrivacy"));
                }
        );
        this.userPrivacyItem = new WeakReference<>(userPrivacyItemView);
        // 关于我们
        ITextArrowItemView aboutUsItemView = aboutGroup.addArrowItem(
                getString(R.string.item_about_us),
                getString(R.string.item_about_us_desc),
                v -> {
                    openBrowserByAssetsFile(getLocalUrl("aboutUs"));
                }
        );
        this.aboutUsItem = new WeakReference<>(aboutUsItemView);
        // 特别鸣谢
        ITextArrowItemView thanksItemView = aboutGroup.addArrowItem(
                getString(R.string.item_about_thanks),
                getString(R.string.item_about_thanks_desc),
                v -> {
                    openBrowserByAssetsFile(getLocalUrl("thanks"));
                }
        );
        this.thanksItem = new WeakReference<>(thanksItemView);
    }

    @Override
    public void dispose() {
        this.openSourceItem = null;
        this.userAgreementsItem = null;
        this.userPrivacyItem = null;
        this.aboutUsItem = null;
        this.thanksItem = null;
    }

    private void openBrowserByAssetsFile(String filePath) {
        openBrowser("file:///android_asset/" + filePath);
    }

    private String getLocalUrl(String name) {
        if (LocaleUtils.isChinese()) {
            return "web/" + name + "-zh"+ "/index.html";
        }
        return "web/" + name + "/index.html";
    }
}
