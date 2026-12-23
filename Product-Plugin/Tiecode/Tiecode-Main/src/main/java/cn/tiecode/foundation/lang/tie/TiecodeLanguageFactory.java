package cn.tiecode.foundation.lang.tie;

import com.rapid.api.lang.Language;
import com.rapid.api.lang.factory.LanguageFactory;

public class TiecodeLanguageFactory implements LanguageFactory {
    public final static String FILE_EXT = "t";

    @Override
    public String getLanguageId() {
        return TiecodeLanguage.ID;
    }

    @Override
    public String getAssociateFileType() {
        return FILE_EXT;
    }

    @Override
    public Language newLanguage() {
        return new TiecodeLanguage();
    }
}
