package studio.java;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.spelling.SpellingChecker;
import com.rapid.api.spelling.dictionary.Dictionary;
import com.rapid.api.spelling.loader.ResourcesLoader;
import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.app.AndroidPlugin;
import com.rapid.util.android.ContextUtils;

import studio.java.base.lang.java.color.JavaColorConfigGroup;
import studio.java.base.util.ContextLocal;

public class JavaPluginApplication extends AndroidPlugin {

    @Override
    public void onInit(DvmPluginDescriptor descriptor) {
        ResourcesLoader loader = new ResourcesLoader();
        ClassLoader classLoader = JavaPluginApplication.class.getClassLoader();
        assert classLoader != null;
        Dictionary baseDic = loader.load(classLoader, "studio/java/english.0");
        Dictionary javaDic = loader.load(classLoader, "studio/java/java.0");
        SpellingChecker spellingChecker = getService(ProjectServiceKeys.SPELLING_CHECKER);
        spellingChecker.addDictionary(baseDic);
        spellingChecker.addDictionary(javaDic);

        /*try {
            XmlNodeParser parser = new XmlNodeParser();
            parser.parseXml(new File(Environment.getExternalStorageDirectory(),
                    "Download/activity_android_property_modify.xml"));
        } catch (XmlPullParserException | IOException e) {
            e.printStackTrace();
        }*/
    }

    @Override
    public void onUiVisible() {
        Context context = ContextLocal.currentContext();
        IconService iconProvider = getService(CommonServiceKeys.ICON);
        iconProvider.putFileIcon(
                ContextUtils.getDrawable(context, R.drawable.ic_file_kotlin),
                "kt"
        );
        iconProvider.putFileIcon(
                ContextUtils.getDrawable(context, R.drawable.ic_file_gradle),
                "gradle"
        );
        iconProvider.putFileIcon(
                ContextUtils.getDrawable(context, R.drawable.ic_file_proguard),
                "pro"
        );
    }

    @Override
    public void openByUri(Uri uri) {
        String key = uri.getQuery();
        Context context = ContextLocal.currentContext();
        Toast.makeText(context, "从浏览器启动: Java项目管理器\nQuery: " + key, Toast.LENGTH_LONG).show();
    }
}
