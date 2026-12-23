package com.qiplat.develop.framework.domain.editor.color;

import com.rapid.api.component.widget.editor.BaseColorConfigGroup;
import com.rapid.api.component.widget.editor.ColorConfig;
import com.rapid.api.component.widget.editor.ColorConfigGroup;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.api.component.widget.editor.HighlightToken;
import com.rapid.api.component.widget.editor.SampleCode;
import com.rapid.util.collection.CollectionUtils;

import java.util.List;

public class BasicColorConfigGroup extends BaseColorConfigGroup {
    private final static String SAMPLE_TEXT = "@" + ID_BASIC + "\n" +
            "#KEYWORD#Keyword\n" +
            "#COMMENT# // Comment\n" +
            "#LITERAL#123456\n" +
            "#STRING#\"String\"\n" +
            "#OPERATOR#+#OPERATOR#-#OPERATOR#*#OPERATOR#/\n" +
            "#VARIABLE#Variable\n" +
            "#FUNCTION#Function()\n" +
            "#CLASS#TypeName";

    public BasicColorConfigGroup() {
        addConfigItem(new ColorConfig(HighlightToken.KEYWORD, ColorConfig.KEYWORD, "关键字"));
        addConfigItem(new ColorConfig(HighlightToken.COMMENT, ColorConfig.COMMENT, "注释"));
        addConfigItem(new ColorConfig(HighlightToken.LITERAL, ColorConfig.LITERAL, "常量"));
        addConfigItem(new ColorConfig(HighlightToken.STRING, ColorConfig.STRING, "字符串"));
        addConfigItem(new ColorConfig(HighlightToken.OPERATOR, ColorConfig.OPERATOR, "操作符"));
        addConfigItem(new ColorConfig(HighlightToken.VARIABLE, ColorConfig.VARIABLE, "变量/字段"));
        addConfigItem(new ColorConfig(HighlightToken.FUNCTION, ColorConfig.FUNCTION, "方法/函数"));
        addConfigItem(new ColorConfig(HighlightToken.CLASS, ColorConfig.CLASS, "类型名称"));
    }

    public BasicColorConfigGroup(List<ColorConfig> colorConfigs) {
        super(colorConfigs);
    }

    @Override
    public String getLanguageId() {
        return ID_BASIC;
    }

    @Override
    public String getName() {
        return "基础高亮";
    }

    @Override
    public SampleCode getSampleCode(EditorTheme editorTheme) {
        return SampleCode.fromCsml(SAMPLE_TEXT, editorTheme);
    }

    @Override
    public ColorConfigGroup copy() {
        List<ColorConfig> colorConfigs = CollectionUtils.deepCopy(items);
        return new BasicColorConfigGroup(colorConfigs);
    }

}
