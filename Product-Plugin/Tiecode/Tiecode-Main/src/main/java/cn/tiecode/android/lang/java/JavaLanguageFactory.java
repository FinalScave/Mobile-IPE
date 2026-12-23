package cn.tiecode.android.lang.java;

import com.rapid.api.lang.Language;
import com.rapid.api.lang.factory.LanguageFactory;

public class JavaLanguageFactory implements LanguageFactory {
    @Override
    public String getLanguageId() {
        return JavaLanguage.ID;
    }

    @Override
    public String getAssociateFileType() {
        return "java";
    }

    @Override
    public Language newLanguage() {
        return new JavaLanguage();
    }
}
