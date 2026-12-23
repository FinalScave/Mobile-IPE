package com.qiplat.develop.framework.common.intent;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.intent.IntentLaunchHandler;
import com.rapid.api.framework.project.ProjectActionKeys;
import com.qiplat.develop.framework.project.base.temp.TempContentProject;
import com.qiplat.develop.framework.project.base.temp.TempContentProjectManager;
import com.rapid.util.file.FileUtils;
import com.rapid.util.file.StreamUtils;

import java.io.IOException;
import java.io.InputStream;

public class ContentBrowsingHandler implements IntentLaunchHandler {
    @Override
    public boolean canHandleFile(String path) {
        return true;
    }

    @Override
    public boolean canHandleFile(Uri uri) {
        return true;
    }

    @Override
    public void handleFile(Context context, String path, LaunchPresentation presentation) {
        /*LanguageService languageProvider = Qiplat.getProvider(DomainProviderKeys.LANGUAGE);
        LanguageFactory factory = languageProvider.findLanguageFactory(FileUtils.getFileExtension(path));
        if (factory == null) {
            presentation.exitApp("不支持打开该文件", Toast.LENGTH_SHORT);
            return;
        }*/
        try {
            String name = FileUtils.getFileName(path);
            String content = FileUtils.readFile(path);
            openVirtualContentProject(name, content, null, presentation);
        } catch (IOException e) {
            e.printStackTrace();
            presentation.exitApp("打开文件失败", Toast.LENGTH_SHORT);
        }
    }

    @Override
    public void handleFile(Context context, Uri uri, LaunchPresentation presentation) {
        /*LanguageService languageProvider = Qiplat.getProvider(DomainProviderKeys.LANGUAGE);
        LanguageFactory factory = languageProvider.findLanguageFactory(FileUtils.getFileExtension(uri.getPath()));
        if (factory == null) {
            presentation.exitApp("不支持打开该文件", Toast.LENGTH_SHORT);
            return;
        }*/
        try {
            String name = FileUtils.getFileName(uri.getPath());
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            String content = StreamUtils.readStream(inputStream);
            openVirtualContentProject(name, content, context.getContentResolver().openInputStream(uri), presentation);
        } catch (IOException e) {
            e.printStackTrace();
            presentation.exitApp("打开文件失败", Toast.LENGTH_SHORT);
        }
    }

    private void openVirtualContentProject(String name, String content, InputStream inputStream, LaunchPresentation presentation) {
        TempContentProject project;
        if (inputStream == null) {
            project = new TempContentProject(name, content);
        }else {
            project = new TempContentProject(name, content,inputStream);
        }

        presentation.run(() -> {
            Platform.getFramework().performAction2(
                    ProjectActionKeys.OPEN_PROJECT, project, TempContentProjectManager.getInstance());
        });
    }
}
