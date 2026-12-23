package cn.tiecode.foundation.lang.tie.engine;

import com.rapid.api.lang.engine.AbstractProvider;
import com.rapid.api.lang.engine.CancellationToken;

import cn.tiecode.compiler.TCIDEService;

public abstract class TiecodeProvider extends AbstractProvider<TiecodeLanguageContext> {
    public TiecodeProvider(TiecodeLanguageContext context) {
        super(context);
    }

    protected CancellationToken.Subscription bindNativeCancel(CancellationToken token, TCIDEService ideService) {
        if (token == null || ideService == null) {
            return CancellationToken.Subscription.NONE;
        }
        return token.onCancel(ideService::cancel);
    }
}
