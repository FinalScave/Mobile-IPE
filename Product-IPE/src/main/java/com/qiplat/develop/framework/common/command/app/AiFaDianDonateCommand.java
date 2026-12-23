package com.qiplat.develop.framework.common.command.app;

import static com.rapid.api.Platform.getActivity;

import android.app.Activity;
import android.content.Intent;

import com.qiplat.develop.framework.common.command.NoResultCommand;
import com.qiplat.develop.page.module.browser.Browser;
import com.rapid.api.component.page.AnimActionablePage;
import com.rapid.api.framework.common.command.Arguments;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.util.android.LocaleUtils;

public class AiFaDianDonateCommand extends NoResultCommand {
    public AiFaDianDonateCommand() {
        super(GROUP_APP);
    }

    @Override
    public void run(Arguments args) {
        Activity activity = getActivity();
        Intent sponsorIntent = new Intent(activity, Browser.class);
        sponsorIntent.putExtra(IntentKeys.WEB_URL, "https://afdian.com/a/qiplat");
        if (activity instanceof AnimActionablePage) {
            ((AnimActionablePage) activity).mStartActivity(sponsorIntent);
        } else {
            activity.startActivity(sponsorIntent);
        }
    }

    @Override
    public String getId() {
        return "app.donate";
    }

    @Override
    public String getDisplayName() {
        return LocaleUtils.isChinese() ? "捐赠" : "Donate";
    }
}
