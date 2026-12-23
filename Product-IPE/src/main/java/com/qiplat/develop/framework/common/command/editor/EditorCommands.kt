package com.qiplat.develop.framework.common.command.editor

import com.rapid.api.Platform
import com.rapid.api.component.widget.editor.Editor
import com.rapid.api.framework.common.command.Arguments
import com.rapid.api.framework.common.command.Command.GROUP_EDITOR
import com.rapid.api.framework.domain.DomainDataKeys
import com.rapid.boot.annotation.CommandRegistry

class EditorCommands {
    companion object {
        @JvmStatic
        @CommandRegistry(group = GROUP_EDITOR, id = "editor.gotoPosition",
            displayName = "跳转至指定行", displayNameEn = "Go to specified line")
        fun gotoPosition(args: Arguments) {
            val editor = (Platform.getData(DomainDataKeys.WINDOW) as? Editor) ?: return
            val line = args.getOrDefaultAndCast("line", 0)
            val column = args.getOrDefaultAndCast("column", 0)
            editor.gotoPosition(line, column)
        }
    }
}