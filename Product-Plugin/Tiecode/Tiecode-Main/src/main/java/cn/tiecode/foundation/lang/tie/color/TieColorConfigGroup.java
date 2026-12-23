package cn.tiecode.foundation.lang.tie.color;

import com.rapid.api.component.widget.editor.BaseColorConfigGroup;
import com.rapid.api.component.widget.editor.ColorConfig;
import com.rapid.api.component.widget.editor.ColorConfigGroup;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.api.component.widget.editor.SampleCode;
import com.rapid.util.collection.CollectionUtils;

import java.util.List;

public class TieColorConfigGroup extends BaseColorConfigGroup {
    private final static String SAMPLE_TEXT = "@tiecode\n" +
            "#KEYWORD#类 #CLASS#我的类\n" +
            "    #COMMENT#// 注释\n" +
            "    #KEYWORD#事件 #CLASS#我的类#OPERATOR#:#FUNCTION#创建完毕#OPERATOR#()\n" +
            "        #KEYWORD#变量 #VARIABLE#我的变量 #OPERATOR#= #LITERAL#1 #OPERATOR#+ #LITERAL#1\n" +
            "        #FUNCTION#弹出提示#OPERATOR#(#STRING#\"示例: \" #OPERATOR#+ #VARIABLE#我的变量#OPERATOR#)\n" +
            "    #KEYWORD#结束 #KEYWORD#事件\n" +
            "    \n" +
            "    #OPERATOR#@#ANNOTATION#输出名#OPERATOR#(#STRING#\"MyMethod\"#OPERATOR#)\n" +
            "    #KEYWORD#方法 #FUNCTION#我的方法#OPERATOR#(#VARIABLE#参数1: #CLASS#整数#OPERATOR#)\n" +
            "        #KEYWORD#变量 #VARIABLE#数字1: #CLASS#大数字 #OPERATOR#= #STRING#\"1234654898655565555\"\n" +
            "        #FUNCTION#调试输出#OPERATOR#(#VARIABLE#数字1#OPERATOR#)\n" +
            "    #KEYWORD#结束 #KEYWORD#方法\n" +
            "#KEYWORD#结束 #KEYWORD#类";

    public TieColorConfigGroup() {
        addConfigItem(new ColorConfig(TieHighlightToken.ANNOTATION,
                TieHighlightToken.KEY_ANNOTATION, "注解", ColorConfig.FUNCTION));
    }

    public TieColorConfigGroup(List<ColorConfig> colorConfigs) {
        super(colorConfigs);
    }

    @Override
    public String getLanguageId() {
        return "tiecode";
    }

    @Override
    public String getParentId() {
        return ID_BASIC;
    }

    @Override
    public String getName() {
        return "结绳";
    }

    @Override
    public SampleCode getSampleCode(EditorTheme editorTheme) {
        return SampleCode.fromCsml(SAMPLE_TEXT, editorTheme);
    }

    @Override
    public ColorConfigGroup copy() {
        List<ColorConfig> colorConfigs = CollectionUtils.deepCopy(items);
        return new TieColorConfigGroup(colorConfigs);
    }
}
