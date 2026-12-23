package com.qiplat.develop.framework.domain.page.structure

import com.rapid.api.ext.framework.BaseUndoableAction
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.TreeNode
import com.rapid.framework.action.UndoableAction1

abstract class FileUndoableAction : BaseUndoableAction(), UndoableAction1<TreeNode<PSObject>> {
}