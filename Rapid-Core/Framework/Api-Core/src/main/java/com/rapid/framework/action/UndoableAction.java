package com.rapid.framework.action;

/**
 * 支持撤销的动作
 */
public interface UndoableAction extends Action {

    /**
     * 撤销
     */
    void undo();

    /**
     * 重做
     */
    void redo();
}
