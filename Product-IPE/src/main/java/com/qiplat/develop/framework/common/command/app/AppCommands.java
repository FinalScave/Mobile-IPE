package com.qiplat.develop.framework.common.command.app;

import android.app.Activity;
import android.content.Intent;

import com.qiplat.develop.AppConfig;
import com.qiplat.develop.framework.InternalActionKeys;
import com.qiplat.develop.page.module.program.ProgramManage;
import com.qiplat.develop.page.module.setting.AppSettings;
import com.rapid.api.Platform;
import com.rapid.api.component.input.TextRequest;
import com.rapid.api.component.page.AnimActionablePage;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.command.Arguments;
import com.rapid.api.framework.common.command.Command;
import com.rapid.api.framework.common.interaction.UserInputService;
import com.rapid.boot.annotation.CommandRegistry;

/**
 * Created by Scave on 2024/12/5
 */
public class AppCommands {
    @CommandRegistry(group = Command.GROUP_APP, id = "app.checkUpdate",
            displayName = "检测更新", displayNameEn = "Check Update")
    public static void checkUpdate() {
        Platform.getFramework().performAction0(InternalActionKeys.CHECK_UPDATE);
    }

    @CommandRegistry(group = Command.GROUP_APP, id = "app.enterOfficialSite",
            displayName = "进入官网", displayNameEn = "Enter Official Site")
    public static void enterOfficialSite() {
        Platform.openBrowser(AppConfig.Web.URL_OFFICIAL);
    }

    @SuppressWarnings("unchecked")
    @CommandRegistry(group = Command.GROUP_APP, id = "app.enterSetting",
            displayName = "进入设置", displayNameEn = "Enter Setting")
    public static void enterSettings() {
        Activity activity = Platform.getActivity();
        Intent intent = new Intent(activity, AppSettings.class);
        if (activity instanceof AnimActionablePage) {
            ((AnimActionablePage) activity).mStartActivity(intent);
        } else {
            activity.startActivity(intent);
        }
    }

    @SuppressWarnings("unchecked")
    @CommandRegistry(group = Command.GROUP_APP, id = "app.managePlugin",
            displayName = "管理插件", displayNameEn = "Manage Plugins")
    public static void managePlugin() {
        Activity activity = Platform.getActivity();
        Intent intent = new Intent(activity, ProgramManage.class);
        if (activity instanceof AnimActionablePage) {
            ((AnimActionablePage) activity).mStartActivity(intent);
        } else {
            activity.startActivity(intent);
        }
    }

    @CommandRegistry(group = Command.GROUP_APP, id = "app.openTerminal",
            displayName = "打开终端", displayNameEn = "Open Terminal")
    public static void openTerminal() {
        Platform.openConsole("");
    }

    @CommandRegistry(group = Command.GROUP_APP, id = "app.openUrl",
            displayName = "打开网址/URL", displayNameEn = "Open URL")
    public static void openUrl(Arguments args) {
        if (args.has("url")) {
            Platform.openBrowser(args.getAndCast("url"));
        } else {
            UserInputService service = Platform.getService(CommonServiceKeys.USER_INPUT);
            String url = service.showInput(
                    new TextRequest("请输入网址", "http://", true));
            if (url != null) {
                Platform.openBrowser(url);
            }
        }
    }
}
