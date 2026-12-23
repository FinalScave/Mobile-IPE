package studio.java.base.lang.java.color;

import com.rapid.api.component.widget.editor.BaseColorConfigGroup;
import com.rapid.api.component.widget.editor.ColorConfig;
import com.rapid.api.component.widget.editor.ColorConfigGroup;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.api.component.widget.editor.SampleCode;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.collection.CollectionUtils;

import java.io.IOException;
import java.util.List;

import studio.java.base.util.ContextLocal;

public class JavaColorConfigGroup extends BaseColorConfigGroup {
    public JavaColorConfigGroup() {
        addConfigItem(new ColorConfig(JavaHighlightToken.INTERFACE,
                JavaHighlightToken.KEY_INTERFACE, "接口名", ColorConfig.CLASS));
        addConfigItem(new ColorConfig(JavaHighlightToken.ENUM,
                JavaHighlightToken.KEY_ENUM, "枚举常量", ColorConfig.VARIABLE));
        addConfigItem(new ColorConfig(JavaHighlightToken.ANNOTATION,
                JavaHighlightToken.KEY_ANNOTATION, "注解", ColorConfig.FUNCTION));
    }

    public JavaColorConfigGroup(List<ColorConfig> colorConfigs) {
        super(colorConfigs);
    }

    @Override
    public String getLanguageId() {
        return "java";
    }

    @Override
    public String getParentId() {
        return ID_BASIC;
    }

    @Override
    public String getName() {
        return "Java";
    }

    @Override
    public SampleCode getSampleCode(EditorTheme editorTheme) {
        try {
            String text = AssetUtils.readAsset(ContextLocal.currentContext(), "java.csml");
            return SampleCode.fromCsml(text, editorTheme);
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public ColorConfigGroup copy() {
        List<ColorConfig> colorConfigs = CollectionUtils.deepCopy(items);
        return new JavaColorConfigGroup(colorConfigs);
    }
}
