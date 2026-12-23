package com.rapid.api.lang.engine.action;

import com.rapid.api.lang.engine.baseModel.WorkspaceEdit;

public class CodeAction {
    public String title;
    public WorkspaceEdit workspaceEdit;
    public Runnable work;
}
