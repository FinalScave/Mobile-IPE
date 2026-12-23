package cn.tiecode.foundation.menu.editor.action;

import com.rapid.api.Platform;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.ext.framework.BaseAction;
import com.rapid.api.lang.engine.LanguageEngine;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.framework.vfs.VirtualFile;

import cn.tiecode.compiler.foundation.TCPosition;
import cn.tiecode.compiler.ide.TCCodeActionResult;
import cn.tiecode.compiler.ide.TCCursorParams;
import cn.tiecode.foundation.lang.tie.TiecodeLanguage;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageEngine;

/**
 * 添加事件
 */
public class AddEventOrMethodAction extends BaseAction implements CodeAction {
    private TCCodeActionResult codeActionResult;

    @Override
    public void checkAction(VirtualFile virtualFile, int line, int column, CheckActionCallback callback) {
        ProjectManager<?> projectManager = getProjectFramework().getActiveManager();
        LanguageEngine languageEngine = projectManager.getService(LanguageManager.class).getEngine(TiecodeLanguage.ID);
        if (languageEngine == null) {
            return;
        }
        TiecodeLanguageContext languageContext = ((TiecodeLanguageEngine) languageEngine).getContext();
        TCCursorParams cursorParams = new TCCursorParams();
        cursorParams.uri = virtualFile.asURI();
        cursorParams.position = new TCPosition(line, column);
        codeActionResult = languageContext.getIDEService().generateEvent(cursorParams);
        if (codeActionResult == null || codeActionResult.actions == null || codeActionResult.actions.isEmpty()) {
            callback.onNoAction("无法添加事件/方法");
            return;
        }
        callback.onHasAction();
    }

    @Override
    public void perform(Editor arg) {
        if (codeActionResult == null || codeActionResult.actions.isEmpty()) {
            return;
        }
        AddEventOrMethodDialog dialog = new AddEventOrMethodDialog(getActivity(), codeActionResult);
        dialog.showForUser(arg);
    }
}
