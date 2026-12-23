package com.qiplat.develop.page.project.domain.content;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.qiplat.develop.R;
import com.qiplat.develop.page.project.domain.util.CodeEditorDriver;
import com.qiplat.develop.page.project.domain.util.EditorHelper;
import com.qiplat.open.ui.util.VibratorUtils;
import com.qiplat.open.ui.widget.bar.QiFindingOperationBar;
import com.qiplat.open.ui.widget.bar.QiOperatorInputBar;
import com.qiplat.open.ui.widget.menu.QiPopupMenu;
import com.rapid.android.ui.widget.menu.MenuItem;
import com.rapid.android.ui.widget.partial.PartialPage;
import com.rapid.android.ui.widget.window.WindowPersistUtil;
import com.rapid.android.ui.widget.window.WindowsView;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.api.component.widget.window.Editable;
import com.rapid.api.component.widget.window.Replaceable;
import com.rapid.api.component.widget.window.Searchable;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.framework.domain.DomainEventKeys;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorCodeMenuService;
import com.rapid.api.framework.domain.editor.EditorMenuAction;
import com.rapid.api.framework.domain.window.TabMenuService;
import com.rapid.api.framework.domain.window.WindowService;
import com.rapid.api.framework.project.ProjectDataKeys;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.lang.DefaultOperatorProvider;
import com.rapid.api.framework.project.lang.OperatorProvider;
import com.rapid.api.lang.Language;
import com.rapid.api.lang.factory.LanguageFactory;
import com.rapid.api.project.Project;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.framework.ContextFramework;
import com.rapid.framework.data.notification.Banner;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.framework.extension.SafeCommand;
import com.rapid.framework.vfs.UnsupportedProtocolException;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystems;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import io.github.rosemoe.sora.event.LongPressEvent;
import io.github.rosemoe.sora.widget.CodeEditor;

public class BodyPartial extends PartialPage {
    private WindowsView windowContainer;
    private QiOperatorInputBar operatorInputBar;
    private QiFindingOperationBar findingOperationBar;
    private QiPopupMenu editorCodeMenu;
    private WindowService windowService;
    private EditorCodeMenuService editorCodeMenus;
    private LanguageManager languageManager;
    private Language language;
    private Project project;

    private boolean ignoreCase = true;
    private boolean useRegex = true;

    @Override
    public View onCreateView(Context context, ViewGroup container) {
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_domain_content_body, container);
        initOnClick(view);
        return view;
    }

    @Override
    public void onPause() {
        super.onPause();
        saveAllFiles();
        windowContainer.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        windowContainer.onResume();
    }

    public Window getActiveWindow() {
        return windowContainer.getActiveWindow();
    }

    public void startFindMode() {
        Window window = windowContainer.getActiveWindow();
        if (window instanceof Searchable && ((Searchable) window).canSearch()) {
            if (findingOperationBar.getVisibility() == View.GONE) {
                findingOperationBar.setVisibility(View.VISIBLE);
            }
            if (findingOperationBar.isReplacementPartShowing()) {
                findingOperationBar.hideReplacementPart();
            }
        }
    }

    public void startReplaceMode() {
        Window window = windowContainer.getActiveWindow();
        if (window instanceof Replaceable && ((Replaceable) window).canReplace()) {
            if (findingOperationBar.getVisibility() == View.GONE) {
                findingOperationBar.setVisibility(View.VISIBLE);
            }
            if (!findingOperationBar.isReplacementPartShowing()) {
                findingOperationBar.showReplacementPart();
            }
        }
    }

    public void undo() {
        Window window = windowContainer.getActiveWindow();
        if (window instanceof Editable) {
            ((Editable) window).undo();
        }
    }

    public void redo() {
        Window window = windowContainer.getActiveWindow();
        if (window instanceof Editable) {
            ((Editable) window).redo();
        }
    }

    public void saveAllFiles() {
        saveAllFiles(false);
    }

    public boolean onBackPressed() {
        // 如果搜索栏还显示，先隐藏搜索栏
        if (findingOperationBar.getVisibility() == View.VISIBLE) {
            findingOperationBar.setVisibility(View.GONE);
            Window view = windowContainer.getActiveWindow();
            if (view instanceof Searchable) {
                ((Searchable) view).stopSearch();
            }
            return false;
        }
        // 保存文件和窗口状态
        saveAllFiles(true);
        // 清除Window数据
        ContextFramework framework = getFramework();
        framework.removeData(DomainDataKeys.WINDOWS);
        framework.removeData(DomainDataKeys.WINDOW);
        return true;
    }

    public void startWork() {
        //初始化编辑器菜单
        editorCodeMenus = getService(DomainServiceKeys.EDITOR_CODE_MENU);
        editorCodeMenu = new QiPopupMenu(requireContext());

        // 恢复上次未关闭的窗口
        File file = project.getChildFile(Project.FILE_CACHE_WINDOW_STATES);
        try {
            WindowPersistUtil.resumeWindows(file, (url, channel) -> {
                try {
                    URI uri = URI.create(url);
                    VirtualFile virtualFile = VirtualFileSystems.getInstance().makeVirtualFile(uri);
                    if (virtualFile == null) {
                        return null;
                    }
                    return windowContainer.openWindow(virtualFile, channel);
                } catch (UnsupportedProtocolException e) {
                    // ignore
                }
                return null;
            });
        } catch (IOException e) {
            // ignore
        }
    }

    public void showBanner(NotificationLevel level, Banner banner) {
        windowContainer.showBanner(level, banner);
    }

    public void hideBanner() {
        windowContainer.hideBanner();
    }

    private void initOnClick(View view) {
        this.project = getData(ProjectDataKeys.PROJECT);
        this.languageManager = getService(ProjectServiceKeys.LANGUAGE);
        this.windowService = getService(DomainServiceKeys.WINDOW);

        // 初始化查找操作栏
        initFindingBar(view);
        // 初始化多窗口
        initWindows(view);
    }

    private void initWindows(View rootView) {
        this.operatorInputBar = rootView.findViewById(R.id.code_operator_bar);
        this.windowContainer = rootView.findViewById(R.id.code_multi_editor);
        putData(DomainDataKeys.WINDOWS, windowContainer);
        initWindowsEvent();
        TabMenuService tabMenuProvider = getService(DomainServiceKeys.TAB_MENU);
        windowContainer.setTabMenus(tabMenuProvider);
    }

    private void initWindowsEvent() {
        windowContainer.setWindowFactory((session, channel) -> {
            Window window = windowService.createWindow(session, channel);
            if (window instanceof Editor) {
                initEditor(((Editor) window), session);
            }
            getFramework().dispatchEvent(DomainEventKeys.WINDOW,
                    event -> event.onWindowCreate(window, session));
            return window;
        });
        windowContainer.setWindowLifecycleListener(new Windows.WindowLifecycleListener() {
            @Override
            public void onWindowAdd(Window window) {
                getFramework().dispatchEvent(DomainEventKeys.WINDOW,
                        event -> event.onWindowAdd(window));
                if (window instanceof Editor) {
                    Editor editor = ((Editor) window);
                    CodeEditorDriver.getInstance().driveEditor(editor, languageManager);
                }
            }

            @Override
            public void onWindowRemove(Window window) {
                getFramework().dispatchEvent(DomainEventKeys.WINDOW,
                        event -> event.onWindowRemove(window));
            }

            @Override
            public void onWindowSelect(Window window) {
                putData(DomainDataKeys.WINDOW, window);
                if (window instanceof Editor) {
                    showOperatorView();
                    Language newLang = ((Editor) window).getLanguage();
                    if (language == null || language.getClass() != newLang.getClass()) {
                        language = newLang;
                        reloadOperators();
                    }
                } else {
                    hideOperatorView();
                }
                getFramework().dispatchEvent(DomainEventKeys.WINDOW,
                        event -> event.onWindowSelect(window));
            }
        });
        windowContainer.setOnKeyboardChangeListener(isShow -> {
            if (isShow) {
                showOperatorView();
            } else {
                hideOperatorView();
            }
        });
    }

    private void initEditor(Editor editor, VirtualFile virtualFile) {
        EditorTheme theme = getService(DomainServiceKeys.EDITOR_THEME).getTheme();
        editor.setTheme(theme);
        CodeEditor codeEditor = EditorHelper.tryGetWindowedEditor(editor);
        if (codeEditor == null) {
            return;
        }
        codeEditor.subscribeEvent(LongPressEvent.class, (event, unsubscribe) -> {
            VibratorUtils.longClick(requireContext());
            List<MenuItem> items = new ArrayList<>();
            for (EditorMenuAction action : editorCodeMenus.getMenuActions()) {
                if (action.isEnabled(editor)) {
                    items.add(MenuItem.fromAction(action));
                }
            }
            if (items.isEmpty()) {
                return;
            }
            editorCodeMenu.setItems(items);
            editorCodeMenu.setOnMenuItemClickListener(item -> {
                EditorMenuAction menuAction = editorCodeMenus.getMenuAction(item.getId());
                SafeCommand.exec(menuAction, obj -> obj.perform(editor));
            });
            editorCodeMenu.setOnDismissListener(() -> {
                if (codeEditor instanceof Editor) {
                    ((Editor) codeEditor).setDisablePanels(false);
                }
            });
            int x = (int) codeEditor.getCharOffsetX(event.getLine(), event.getColumn());
            int y = (int) codeEditor.getCharOffsetY(event.getLine(), event.getColumn());
            if (codeEditor instanceof Editor) {
                ((Editor) codeEditor).setDisablePanels(true);
            }
            editorCodeMenu.showAtLocation(codeEditor, x, y);
        });
        LanguageFactory factory = languageManager.findLanguageFactory(virtualFile.getExtension());
        if (factory == null) {
            return;
        }
        Language newLang = factory.newLanguage();
        editor.setLanguage(newLang);
    }

    @SuppressLint("NewApi")
    private void initFindingBar(View rootView) {
        this.findingOperationBar = rootView.findViewById(R.id.code_finding_bar);
        findingOperationBar.setFindingPresentation(new QiFindingOperationBar.FindingPresentation() {
            @Override
            public void switchTextCase(boolean ignoreCase) {
                BodyPartial.this.ignoreCase = ignoreCase;
                updateSearch();
            }

            @Override
            public void switchRegex(boolean useRegex) {
                BodyPartial.this.useRegex = useRegex;
                updateSearch();
            }

            @Override
            public void onSearchTextChange(@NonNull String text) {
                Window window = windowContainer.getActiveWindow();
                if (window instanceof Searchable) {
                    ((Searchable) window).search(text, ignoreCase, useRegex);
                }
            }

            @Override
            public void searchPrevious() {
                Window window = windowContainer.getActiveWindow();
                if (window instanceof Searchable && ((Searchable) window).canSearch()) {
                    ((Searchable) window).gotoPrevious();
                }
            }

            @Override
            public void searchNext() {
                Window window = windowContainer.getActiveWindow();
                if (window instanceof Searchable && ((Searchable) window).canSearch()) {
                    ((Searchable) window).gotoNext();
                }
            }

            @Override
            public void replaceCurrent(@NonNull String replacement) {
                Window window = windowContainer.getActiveWindow();
                if (window instanceof Replaceable && ((Replaceable) window).canReplace()) {
                    ((Replaceable) window).replaceThis(replacement);
                }
            }

            @Override
            public void replaceAll(@NonNull String replacement) {
                Window window = windowContainer.getActiveWindow();
                if (window instanceof Replaceable && ((Replaceable) window).canReplace()) {
                    ((Replaceable) window).replaceAll(replacement, () -> {
                        Toast.makeText(requireContext(), R.string.tip_replace_finish, Toast.LENGTH_SHORT).show();
                    });
                }
            }

            private void updateSearch() {
                Window window = windowContainer.getActiveWindow();
                if (window instanceof Searchable && ((Searchable) window).canSearch()) {
                    ((Searchable) window).search(
                            findingOperationBar.getSearchText(),
                            ignoreCase, useRegex
                    );
                }
            }
        });
    }

    private void saveAllFiles(boolean projectIsClosed) {
        windowContainer.saveAll();
        try {
            WindowPersistUtil.persistWindows(windowContainer,
                    project.getChildFile(Project.FILE_CACHE_WINDOW_STATES));
        } catch (IOException e) {
            // ignore
        }
        getFramework().dispatchEvent(DomainEventKeys.WINDOW, handler -> {
            handler.onSave(windowContainer, projectIsClosed);
        });
    }

    private void showOperatorView() {
        operatorInputBar.setWillNotDraw(true);
        operatorInputBar.setVisibility(View.VISIBLE);
    }


    private void hideOperatorView() {
        operatorInputBar.setWillNotDraw(false);
        operatorInputBar.setVisibility(View.GONE);
    }

    private void reloadOperators() {
        if (language == null)
            return;
        // 添加符号按钮
        if (languageManager != null) {
            OperatorProvider provider = languageManager.getOperatorProvider(language);
            if (provider == null) {
                provider = new DefaultOperatorProvider();
            }
            final OperatorProvider finalProvider = provider;
            operatorInputBar.setOperators(provider.getOperators(), ch -> {
                Window window = windowContainer.getActiveWindow();
                if (!(window instanceof Editor)) {
                    return;
                }
                finalProvider.performClick((Editor) window, ch);
            });
        }
        // 添加Tab
        operatorInputBar.addOperatorToFront('→', ch -> {
            Window window = windowContainer.getActiveWindow();
            CodeEditor codeEditor = EditorHelper.tryGetWindowedEditor(window);
            if (codeEditor != null) {
                codeEditor.onKeyDown(KeyEvent.KEYCODE_TAB, new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_TAB));
            }
        });
    }
}