package com.qiplat.develop.framework.program.menu;

import android.graphics.drawable.Drawable;

import com.qiplat.develop.BuildConfig;
import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.program.menu.BaseProgramMenuAction;
import com.rapid.framework.document.Locale;
import com.rapid.framework.extension.ExtensionManager;
import com.rapid.framework.extension.document.ExtensionPointDocumentGenerator;
import com.rapid.framework.program.wrapper.ProgramWrapper;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;

public class GenerateExtensionDocumentMenuAction extends BaseProgramMenuAction {

    @Override
    public String getId() {
        return "genDoc";
    }

    @Override
    public String getTitle() {
        return "生成扩展文档";
    }

    @Override
    public Drawable getIcon() {
        return null;
    }

    @Override
    public void perform(ProgramWrapper<?,?,?> arg) {
        ExtensionPointDocumentGenerator generator = new ExtensionPointDocumentGenerator();
        ExtensionManager extensionManager = Platform.getExtensionManager();
        String text = generator.generateMarkdown(extensionManager, Locale.CHINESE);
        File txtFile = new File(
                getSystemPath().getPublicPath(PublicPath.CACHE), "扩展点介绍.md");
        try {
            FileUtils.writeFile(text, txtFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean isEnabled(ProgramWrapper<?,?,?> arg) {
        return BuildConfig.DEBUG;
    }
}
