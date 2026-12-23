package studio.java.base.lang.kotlin;

import com.rapid.api.lang.Language;
import com.rapid.api.lang.factory.LanguageFactory;

public class KotlinLanguageFactory implements LanguageFactory {
    @Override
    public String getLanguageId() {
        return "Kotlin";
    }

    @Override
    public String getAssociateFileType() {
        return "kt";
    }

    @Override
    public Language newLanguage() {
        return new KotlinLanguage();
    }
}
