package com.rapid.android.ui.widget.editor;

import com.rapid.api.component.widget.editor.ColorConfigGroup;
import com.rapid.api.component.widget.editor.ColorConfig;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.util.Pair;
import com.rapid.util.text.StringUtils;

import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

public class QiEditorColorSchema extends EditorColorScheme {
    public QiEditorColorSchema(EditorTheme theme) {
        for (ColorConfigGroup colorConfigGroup : theme.getColorConfigs()) {
            for (ColorConfig colorConfig : colorConfigGroup.getConfigItems()) {
                int color = colorConfig.color;
                if (color == 0 && colorConfig.parentKey != null) {
                    Pair<ColorConfigGroup, ColorConfig> pair = theme.findParentColor(colorConfigGroup.getParentId(), colorConfig.parentKey);
                    if (pair != null && pair.value != null) {
                        color = pair.value.color;
                    }
                }
                setColor(colorConfig.highlightToken, color);
            }
        }
    }
}
