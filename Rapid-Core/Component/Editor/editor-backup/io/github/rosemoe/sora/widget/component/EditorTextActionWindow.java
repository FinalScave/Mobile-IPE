/*
 *    sora-editor - the awesome code editor for Android
 *    https://github.com/Rosemoe/sora-editor
 *    Copyright (C) 2020-2024  Rosemoe
 *
 *     This library is free software; you can redistribute it and/or
 *     modify it under the terms of the GNU Lesser General Public
 *     License as published by the Free Software Foundation; either
 *     version 2.1 of the License, or (at your option) any later version.
 *
 *     This library is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *     Lesser General Public License for more details.
 *
 *     You should have received a copy of the GNU Lesser General Public
 *     License along with this library; if not, write to the Free Software
 *     Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301
 *     USA
 *
 *     Please contact Rosemoe by email 2073412493@qq.com if you need
 *     additional information or have any questions
 */
package io.github.rosemoe.sora.widget.component;

import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;

import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.ext.framework.BaseObject;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorMenuAction;
import com.rapid.api.framework.domain.editor.EditorTextMenuService;

import java.util.List;

import io.github.rosemoe.sora.event.SelectionChangeEvent;
import io.github.rosemoe.sora.widget.CodeEditor;

public class EditorTextActionWindow extends BaseObject implements EditorBuiltinComponent {

    private boolean enabled = true;
    private ActionMode actionMode;
    private final CodeEditor editor;

    public EditorTextActionWindow(CodeEditor editor) {
        this.editor = editor;
        editor.subscribeEvent(SelectionChangeEvent.class, (event, unsubscribe) -> {
            if (!enabled) {
                return;
            }
            if (event.isSelected()) {
                if (actionMode == null) {
                    editor.post(this::start);
                }
            } else {
                dismiss();
            }
        });
    }

    public void start() {
        if (!enabled || actionMode != null) {
            return;
        }
        actionMode = editor.startActionMode(new ActionMode.Callback() {
            @Override
            public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                mode.setTitle(android.R.string.selectTextMode);
                EditorTextMenuService service = getService(DomainServiceKeys.EDITOR_TEXT_MENU);
                List<EditorMenuAction> menuActions = service.getMenuActions();
                for (EditorMenuAction menuAction : menuActions) {
                    MenuItem item = menu.add(menuAction.getTitle());
                    item.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
                    item.setIcon(menuAction.getIcon());
                }
                return true;
            }

            @Override
            public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
                return false;
            }

            @Override
            public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
                EditorTextMenuService service = getService(DomainServiceKeys.EDITOR_TEXT_MENU);
                EditorMenuAction action = service.getMenuActionByTitle(item.getTitle().toString());
                if (action != null) {
                    action.perform((Editor) editor);
                    if (action.dismissAfterPerform()) {
                        mode.finish();
                    }
                }
                return false;
            }

            @Override
            public void onDestroyActionMode(ActionMode mode) {
                actionMode = null;
                editor.setSelection(editor.getCursor().getRightLine(), editor.getCursor().getRightColumn());
            }
        });
    }

    public void dismiss() {
        if (actionMode != null) {
            actionMode.finish();
            actionMode = null;
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            dismiss();
        }
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
