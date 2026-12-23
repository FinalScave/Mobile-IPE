package studio.java.base.lang.groovy;

import com.rapid.api.lang.Language;
import com.rapid.api.lang.factory.LanguageFactory;

public class GroovyLanguageFactory implements LanguageFactory {
    @Override
    public String getLanguageId() {
        return GroovyLanguage.ID;
    }

    @Override
    public String getAssociateFileType() {
        return "gradle";
    }

    @Override
    public Language newLanguage() {
        return new GroovyLanguage();
    }
}
