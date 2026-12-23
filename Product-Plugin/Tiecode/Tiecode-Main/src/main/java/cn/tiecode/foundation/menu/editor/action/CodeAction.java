package cn.tiecode.foundation.menu.editor.action;

import com.rapid.api.component.widget.editor.Editor;
import com.rapid.framework.action.Action1;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 代码操作
 * @author Scave
 */
public interface CodeAction extends Action1<Editor> {
    /**
     * 判断某行某列是否可以操作
     *
     * @param virtualFile
     * @param line    行
     * @param column  列
     */
    void checkAction(VirtualFile virtualFile, int line, int column, CheckActionCallback callback);

    public interface CheckActionCallback {
        void onHasAction();

        void onNoAction(String msg);
    }
}
