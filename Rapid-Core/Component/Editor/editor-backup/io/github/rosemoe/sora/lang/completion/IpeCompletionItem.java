package io.github.rosemoe.sora.lang.completion;

import com.rapid.api.lang.engine.completion.CompletionParams;

public abstract class IpeCompletionItem extends CompletionItem {
    public final com.rapid.api.lang.engine.completion.CompletionItem completionItem;
    public final CompletionParams params;

    public IpeCompletionItem(com.rapid.api.lang.engine.completion.CompletionItem completionItem,
                             CompletionParams params) {
        super(completionItem.label);
        this.completionItem = completionItem;
        this.icon = CompletionDrawable.getDrawable(completionItem.kind);
        this.desc = completionItem.detail;
        this.params = params;
    }

    public void update() {
        this.label = completionItem.label;
        this.icon = CompletionDrawable.getDrawable(completionItem.kind);
        this.desc = completionItem.detail;
    }
}