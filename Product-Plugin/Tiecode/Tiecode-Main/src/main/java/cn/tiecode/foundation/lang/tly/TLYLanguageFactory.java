package cn.tiecode.foundation.lang.tly;

import com.rapid.api.lang.Language;
import com.rapid.api.lang.factory.LanguageFactory;

public class TLYLanguageFactory implements LanguageFactory {
    @Override
    public String getLanguageId() {
        return TLYLanguage.ID;
    }

    @Override
    public String getAssociateFileType() {
        return "tly";
    }

    @Override
    public Language newLanguage() {
        return new TLYLanguage();
    }
}
