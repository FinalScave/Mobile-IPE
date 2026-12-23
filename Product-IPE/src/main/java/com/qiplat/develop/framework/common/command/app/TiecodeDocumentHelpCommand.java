package com.qiplat.develop.framework.common.command.app;

import static com.rapid.api.Platform.openBrowser;

import com.qiplat.develop.AppConfig;
import com.qiplat.develop.framework.common.command.NoResultCommand;
import com.rapid.api.framework.common.command.Arguments;
import com.rapid.util.android.LocaleUtils;

public class TiecodeDocumentHelpCommand extends NoResultCommand {
    public TiecodeDocumentHelpCommand() {
        super(GROUP_APP);
    }

    @Override
    public String getId() {
        return "app.tiecodeDoc";
    }

    @Override
    public String getDisplayName() {
        return LocaleUtils.isChinese() ? "结绳教程文档" : "Tiecode Doc";
    }

    @Override
    public void run(Arguments args) {
        openBrowser(AppConfig.Web.URL_HELP);
    }
}
