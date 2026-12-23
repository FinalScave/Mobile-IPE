package cn.tiecode.foundation.lang.tly.engine;

import com.rapid.api.lang.engine.DefaultLanguageEngine;
import com.rapid.api.lang.engine.LanguageContext;

import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageEngine;

public class TLYLanguageEngine extends DefaultLanguageEngine {
    public TLYLanguageEngine(TiecodeLanguageEngine tiecodeLanguageEngine) {
        setCompletion(new TLYCompletionProvider(tiecodeLanguageEngine.getContext()));
    }

    @Override
    public LanguageContext getContext() {
        return null;
    }
}
