package io.github.rosemoe.sora.lang.completion;

import android.graphics.drawable.Drawable;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.lang.engine.completion.CompletionItemKind;

public final class CompletionDrawable {
    public static Drawable getDrawable(int kind) {
        IconService provider = Platform.getService(CommonServiceKeys.ICON);
        switch (kind) {
            case CompletionItemKind.Class:
            case CompletionItemKind.Interface:
            case CompletionItemKind.Enum:
            case CompletionItemKind.Struct:
                return provider.getIcon(IconService.COMPLETION_ICON_SYMBOL).getDrawable();
            case CompletionItemKind.Field:
            case CompletionItemKind.Variable:
            case CompletionItemKind.Constant:
            case CompletionItemKind.EnumMember:
            case CompletionItemKind.Reference:
                return provider.getIcon(IconService.COMPLETION_ICON_GREEN).getDrawable();
            case CompletionItemKind.Property:
            case CompletionItemKind.Setter:
                return provider.getIcon(IconService.COMPLETION_ICON_RED).getDrawable();
            case CompletionItemKind.Getter:
                return provider.getIcon(IconService.COMPLETION_ICON_PINK).getDrawable();
            case CompletionItemKind.Function:
            case CompletionItemKind.Method:
            case CompletionItemKind.Constructor:
                return provider.getIcon(IconService.COMPLETION_ICON_LIGHT_BLUE).getDrawable();
            case CompletionItemKind.Event:
                return provider.getIcon(IconService.COMPLETION_ICON_BLUE).getDrawable();
            default:
                return null;
        }
    }
}
