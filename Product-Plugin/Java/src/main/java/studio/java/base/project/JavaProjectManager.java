package studio.java.base.project;

import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.project.file.DefaultOpeningOption;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;
import com.rapid.framework.data.notification.Banner;
import com.rapid.api.project.CodeProjectManager;
import com.rapid.framework.data.notification.NotificationLevel;

import java.io.IOException;

import studio.java.base.lang.groovy.GroovyLanguageFactory;
import studio.java.base.lang.java.ClassLanguageFactory;
import studio.java.base.lang.java.JavaLanguage;
import studio.java.base.lang.java.JavaLanguageFactory;
import studio.java.base.lang.java.JavaOperatorProvider;
import studio.java.base.lang.java.engine.JavaLanguageEngine;
import studio.java.base.lang.kotlin.KotlinLanguageFactory;
import studio.java.base.project.file.JavaProjectFileManager;
import studio.java.base.project.option.JarExpansionCase;
import studio.java.base.project.option.JavaClassCreationOption;
import studio.java.base.project.option.SingleInstanceClassCreationOption;

public abstract class JavaProjectManager<T extends BaseJavaProject> extends CodeProjectManager<T> {
    public JavaProjectManager() {
        super();
        this.fileManager = new JavaProjectFileManager<>();
        fileManager.enableProjectJSONFilter();
        fileManager.addPSObjectOpeningOption(DefaultOpeningOption.INSTANCE,
                "java", "kt", "gradle", "pro");
        fileManager.addPSObjectExpansionCase(new JarExpansionCase(), "jar");
        fileManager.addPSObjectCreationOption(new JavaClassCreationOption());
        fileManager.addPSObjectCreationOption(new SingleInstanceClassCreationOption());
        languageManager.registerLanguageFactory(new JavaLanguageFactory());
        languageManager.registerLanguageFactory(new ClassLanguageFactory());
        languageManager.registerLanguageFactory(new KotlinLanguageFactory());
        languageManager.registerLanguageFactory(new GroovyLanguageFactory());
        languageManager.registerEngine(JavaLanguage.ID, new JavaLanguageEngine());
        languageManager.registerOperatorProvider(JavaLanguage.ID, new JavaOperatorProvider());
    }

    @Override
    public void load(BaseJavaProject project, LoadingPresentation presentation) {
        try {
            Banner banner = new Banner("checkToolchain", "正在检查工具链...");
            presentation.showBanner(NotificationLevel.INFO, banner);
            AndroidSdk androidSdk = Platform.getService(ServiceKeys.TOOLCHAIN).getTool(Tool.ANDROID_SDK);
            if (!androidSdk.isInstalled(Platform.getApplicationContext())) {
                try {
                    androidSdk.install(Platform.getApplicationContext());
                } catch (IOException e){
                    presentation.onFailure(e);
                }
            }
            project.sync(presentation);
            /*
            Banner banner = new Banner("checkToolchain", "Checking Android Toolchains...", true);
            presentation.showBanner(NotificationLevel.INFO, banner);
            Context context = ContextLocal.currentContext();
            ToolchainUtils.checkToolChains(context);
            ToolchainUtils.init(context);
            project.sync(presentation);
             */
        } catch (Exception e) {
            e.printStackTrace();
            presentation.onFailure(e);
        }
    }
}
