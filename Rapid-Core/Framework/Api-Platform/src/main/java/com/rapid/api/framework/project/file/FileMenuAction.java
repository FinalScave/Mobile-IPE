package com.rapid.api.framework.project.file;

import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;
import com.rapid.framework.action.menu.MenuAction;

public interface FileMenuAction extends MenuAction<TreeNode<PSObject>> {

    String ID_REFRESH_DIR = "ID_REFRESH_DIR";
    String ID_CREATE_DIR = "ID_CREATE_DIR";
    String ID_CREATE_FILE = "ID_CREATE_FILE";
    String ID_DELETE_FILE = "ID_DELETE_FILE";
    String ID_RENAME_FILE = "ID_RENAME_FILE";
    String ID_IMPORT_FILE = "ID_IMPORT_FILE";
    String ID_IMPORT_PICTURE = "ID_IMPORT_PICTURE";
    String ID_OPEN_FILE = "ID_OPEN_FILE";

    @Override
    default String getParentId() {
        return null;
    }
}
