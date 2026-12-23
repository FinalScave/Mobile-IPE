package com.rapid.api.lang.engine.rename;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.WorkspaceEdit;

/**
 * @author Mobile IDE Project Co-owners
 */
public interface RenameProvider {
    /**
     * 准备重命名
     */
    RenameDetail prepareRename(DocumentPosition documentPosition, CancellationToken token);

    /**
     * 判断是不是合法的命名
     * @param text 文本
     */
    boolean isValidName(String text);

    /**
     * 进行重命名
     */
    WorkspaceEdit rename(DocumentRange documentRange, String newName, CancellationToken token);
}
