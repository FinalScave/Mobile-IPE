package cn.tiecode.foundation.menu.editor.action;

import android.content.Intent;

import com.rapid.android.ui.widget.editor.QiCodeEditor;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.ext.framework.BaseAction;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.util.file.FileUtils;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.io.File;
import java.io.IOException;
import java.net.URI;

import cn.tiecode.android.layout.page.TieAppLayoutDesign;
import cn.tiecode.android.page.TieAppLocalCodePage;
import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.foundation.TCPosition;
import cn.tiecode.compiler.ide.TCCursorParams;
import cn.tiecode.compiler.ide.TCEditUIBindingsResult;
import cn.tiecode.compiler.ide.TCTLYSerializeFormat;
import cn.tiecode.compiler.ide.TCUIBindingSupportInfo;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.TCIDEBridge;
import cn.tiecode.foundation.util.FileSuffixesExt;
import cn.tiecode.html.project.TiecodeHtmlProject;
import io.github.rosemoe.sora.util.TextEditUtils;

public class EditLayoutAction extends BaseAction implements CodeAction {
    public final static String KEY_LAYOUT_FILE = "@layout_path";
    public final static String KEY_CLASS_NAME = "@class_name";
    public final static int MODE_EDIT = 0;
    public final static int MODE_DESIGN = 1;
    private static final int REQUEST_EDIT = 1231;
    private static final Log log = LogFactory.getLog(EditLayoutAction.class);

    protected int mode;
    protected QiCodeEditor editor;
    protected TCUIBindingSupportInfo supportInfo;
    protected TCCursorParams cursorParams;

    @Override
    public void checkAction(VirtualFile virtualFile, int line, int column, CheckActionCallback callback) {
        TCIDEService ideService = TCIDEBridge.getIDEService();
        TCCursorParams cursorParams = new TCCursorParams();
        cursorParams.uri = virtualFile.asURI();
        cursorParams.position = new TCPosition(line, column);
        this.cursorParams = cursorParams;
        supportInfo = ideService.supportUIBinding(cursorParams);
        if (supportInfo.isSupport) {
            callback.onHasAction();
        } else {
            callback.onNoAction(null);
        }
    }

    @Override
    public void perform(Editor arg) {
        this.editor = (QiCodeEditor) arg;
        TiecodeAppProject project = (TiecodeAppProject) getProject();
        //将当前布局缓存，避免丢失
        TCIDEService ideService = TCIDEBridge.getIDEService();
        TCCursorParams cursorParams = getCursorParams();
        String tlyText = ideService.getUIBindings(cursorParams, TCTLYSerializeFormat.TLY_FORMAT);
        if (tlyText == null) {
            tlyText = "";
        }
        File layoutDir = project.getChildFile(TiecodeHtmlProject.CACHE_LAYOUT_DIR);
        layoutDir.mkdirs();
        File layoutFile = new File(layoutDir, supportInfo.element.name + FileSuffixesExt.TIECODE_LAYOUT);
        String path = null;
        try {
            FileUtils.writeFile(tlyText, layoutFile);
            path = layoutFile.getPath();
        } catch (IOException e) {
            e.printStackTrace();
        }
        //根据不同模式跳转到不同界面
        if (mode == MODE_DESIGN) {
            Intent intent = new Intent(getActivity(), TieAppLayoutDesign.class);
            intent.putExtra(KEY_CLASS_NAME, supportInfo.element.name);
            intent.putExtra(KEY_LAYOUT_FILE, path);
            URI uri = editor.getVirtualFile().asURI();
            if ("file".equals(uri.getScheme())) {
                intent.putExtra(TieAppLayoutDesign.CURRENT_PATH, uri.getPath());
            }
            startActivityForResult(intent, REQUEST_EDIT, (requestCode, resultCode, data) -> {
                if (data == null) {
                    return;
                }
                handleActivityResult(data.getStringExtra(KEY_LAYOUT_FILE));
            });
        } else {
            Intent intent = new Intent();
            intent.putExtra(KEY_CLASS_NAME, supportInfo.element.name);
            intent.putExtra(KEY_LAYOUT_FILE, path);
            startPluginPageForResult(TieAppLocalCodePage.class, REQUEST_EDIT, intent, (requestCode, resultCode, data) -> {
                if (data == null) {
                    return;
                }
                handleActivityResult(data.getStringExtra(KEY_LAYOUT_FILE));
            });
        }
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    private void handleActivityResult(String tlyPath) {
        try {
            String tlyText = FileUtils.readFile(tlyPath);
            TCIDEService ideService = TCIDEBridge.getIDEService();
            TCCursorParams cursorParams = getCursorParams();
            TCEditUIBindingsResult uiBindingsResult = ideService.editUIBindings(cursorParams, tlyText, TCTLYSerializeFormat.TLY_FORMAT);
            if (uiBindingsResult == null || uiBindingsResult.edits == null || uiBindingsResult.edits.isEmpty()) {
                log.warn("EditLayoutAction::handleActivityResult, editUIBindings returned empty edits, path=" + tlyPath);
                return;
            }
            TextEditUtils.performTextEdits(editor, TCConvertUtil.convertAsRapidTextEdits(uiBindingsResult.edits));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private TCCursorParams getCursorParams() {
        if (cursorParams != null) {
            return cursorParams;
        }
        DocumentPosition documentPosition = editor.getCursorDocumentPosition();
        return TCConvertUtil.convertAsTCCursorParams(documentPosition);
    }
}
