package cn.tiecode.foundation.lang.tie;

import com.rapid.api.Platform;
import com.rapid.api.lang.engine.LanguageEngine;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.service.LanguageManager;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageEngine;

public class TCIDEBridge {

    public static TCIDEService getIDEService() {
        ProjectManager<?> projectManager = Platform.getProjectFramework().getActiveManager();
        if (projectManager == null) {
            return null;
        }
        LanguageManager languageManager = projectManager.getService(LanguageManager.class);
        if (languageManager == null) {
            return null;
        }
        LanguageEngine languageEngine = languageManager.getEngine(TiecodeLanguage.ID);
        if (!(languageEngine instanceof TiecodeLanguageEngine)) {
            return null;
        }
        TiecodeLanguageContext context = ((TiecodeLanguageEngine) languageEngine).getContext();
        if (context == null) {
            return null;
        }
        return context.getIDEService();
    }

}
