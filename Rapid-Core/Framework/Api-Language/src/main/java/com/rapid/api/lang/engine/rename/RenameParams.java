package com.rapid.api.lang.engine.rename;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;

/**
 * The class store params of renaming operation while the language client posted
 * @author Scave
 */
public class RenameParams {
    /**
     * The only identifier of text document(URI)
     */
    public VirtualFile virtualFile;
    /**
     * The position of renaming operation
     */
    public Position position;
    /**
     * The new name for renaming
     */
    public String newName;
}
