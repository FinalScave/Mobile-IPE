package com.qiplat.develop.framework.domain.page.structure;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;

import com.qiplat.develop.R;
import com.qiplat.develop.framework.domain.viewmodel.ToolPageViewModel;
import com.rapid.android.ui.widget.menu.DynamicActionMenuManager;
import com.rapid.android.ui.widget.tree.ProjectTreeViewAdapter;
import com.qiplat.open.ui.widget.dialog.QiBottomListDialog;
import com.qiplat.open.ui.widget.notification.QiLoadingMaskView;
import com.rapid.android.ui.widget.tree.ProjectStructureView;
import com.rapid.android.ui.widget.tree.ProjectTreeViewHolder;
import com.qiplat.develop.framework.project.component.ProjectStructureState;
import com.qiplat.develop.page.project.domain.Domain;
import com.rapid.api.component.page.side.BaseToolPage;
import com.rapid.api.component.page.side.PageAnchor;
import com.rapid.api.component.page.side.ToolPageMenuRegistry;
import com.rapid.api.component.widget.tree.StructureStates;
import com.rapid.api.component.widget.window.Editable;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.framework.project.ProjectEventKeys;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.FileMenuService;
import com.rapid.api.framework.project.file.ProjectFileExtender;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectFileManager;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.structure.PSExpandableObject;
import com.rapid.api.project.structure.PSFile;
import com.rapid.api.project.structure.PSNavigation;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.PSZipEntry;
import com.rapid.api.project.structure.TreeNode;
import com.rapid.api.project.structure.extension.PSObjectExpansionCase;
import com.rapid.api.project.structure.extension.PSObjectOpeningOption;
import com.rapid.framework.data.document.Position;
import com.rapid.util.TypeUtils;
import com.rapid.util.file.FileUtils;

import java.util.List;

public class ProjectStructurePage extends BaseToolPage
        implements com.rapid.api.component.page.code.ProjectStructurePage, ProjectLifecycleEvent {
    private ProjectFileExtender fileExtender;
    private FileMenuService fileMenuService;
    private DynamicActionMenuManager<TreeNode<PSObject>> menuManager;
    private ProjectStructureView structView;
    private QiLoadingMaskView maskView;
    private int touchX = 0;
    private int touchY = 0;
    /*private ToolPageMenuRegistry toolPageMenuRegistry = ToolPageMenuRegistry.fromActions(
            new UndoFileAction(),
            new RedoFileAction()
    );*/
    private int watcherId = -1;
    private ToolPageViewModel viewModel;

    @Override
    public String getName() {
        return context.getString(R.string.title_domain_left_structure);
    }

    @Override
    public String getPageId() {
        return ID_STRUCTURE;
    }

    @Override
    public View createView(Context context, ViewGroup container) {
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_domain_left_file, container, false);
        initOnClick(view);
        return view;
    }

    @Override
    public PageAnchor getAnchor() {
        return PageAnchor.LEFT;
    }

    @Override
    public ToolPageMenuRegistry getMenus() {
        return null;
    }

    @Override
    public void beforeLoadingProject(Project project, ProjectManager<?> manager) {
        fileExtender = getService(ProjectServiceKeys.FILE_EXTENSION);
        fileMenuService = getService(ProjectServiceKeys.FILE_MENU);
        menuManager = new DynamicActionMenuManager<>(getContext(), fileMenuService);
        menuManager.createPopupMenus();
    }

    @Override
    public void afterLoadingProject(Project project, ProjectManager<?> manager) {
        loadProjectStructure();
        // 恢复结构视图状态
        project.withComponent(ProjectStructureState.class, state -> {
            if (state.expandPaths != null) {
                for (String path : state.expandPaths) {
                    expandPath(path);
                }
            }
            structView.setSelectionFromTop(state.scrollPos, state.scrollTop);
        });

        /*getFramework().addEvent(ProjectEventKeys.FILE, projectFileEvent);
        addFileChangeWatcher(project);*/
    }

    @Override
    public void onCloseProject(Project project, ProjectManager<?> manager) {
        project.withComponent(ProjectStructureState.class, state -> {
            StructureStates viewState = structView.getStructureStates();
            if (viewState != null) {
                state.copyFromViewState(viewState);
            }
        });
        /*if (watcherId != -1) {
            try {
                JNotify.removeWatch(watcherId);
            } catch (JNotifyException e) {
                e.printStackTrace();
            }
        }

        getFramework().removeEvent(ProjectEventKeys.FILE, projectFileEvent);*/
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initOnClick(View view) {
        this.viewModel = new ViewModelProvider((ViewModelStoreOwner) getActivity()).get(ToolPageViewModel.class);
        structView = view.findViewById(R.id.code_file_tree);
        maskView = view.findViewById(R.id.code_load_mask);
        structView.setNodeDataProvider(new ProjectStructureView.NodeDataProvider() {
            @Override
            public void prepare(@NonNull TreeNode<? extends PSObject> node) {
                PSObject obj = node.getSource();
                if (!obj.isDirectory() && obj instanceof PSExpandableObject) {
                    PSObjectExpansionCase expansionCases = fileExtender.getPSObjectExpansionCases(
                            FileUtils.getFileExtension(obj.getName())
                    );
                    if (expansionCases != null) {
                        ((PSExpandableObject) obj).setExtraExpansionCase(expansionCases);
                    }
                }
            }

            @Override
            public boolean isExpandable(@NonNull TreeNode<? extends PSObject> node) {
                return node.getSource().isExpandable();
            }

            @Override
            public boolean useCache(@NonNull TreeNode<? extends PSObject> node) {
                PSObject obj = node.getSource();
                if (obj instanceof PSExpandableObject) {
                    return ((PSExpandableObject) obj).useCache();
                }
                return true;
            }

            @Override
            public boolean sortChildren(@NonNull TreeNode<? extends PSObject> node) {
                PSObject obj = node.getSource();
                if (obj instanceof PSExpandableObject) {
                    return ((PSExpandableObject) obj).sortChildren();
                }
                return true;
            }

            @Override
            public List<? extends PSObject> listChildren(@NonNull TreeNode<? extends PSObject> node) {
                return ((PSExpandableObject) node.getSource()).getChildren(fileExtender.getPSObjectFilters());
            }
        });
        structView.setOnNodeBindListener(new ProjectTreeViewAdapter.OnNodeBindListener() {
            @Override
            public void onBind(ProjectTreeViewHolder holder, TreeNode<PSObject> node) {
                holder.stateIconView.setOnClickListener((v) -> structView.toggleNodeState(node));
                getFramework().dispatchEvent(ProjectEventKeys.FILE_UI, event -> event.onBindView(holder, node));
            }
        });
        structView.setOnNodeClickListener(node -> {
            PSObject obj = node.getSource();
            if (obj instanceof PSExpandableObject && obj.isDirectory()) {
                return true;
            }
            openPSObject(obj);
            return false;
        });
        structView.setOnNodeLongClickListener(new ProjectStructureView.OnNodeLongClickListener() {
            @Override
            public boolean onNodeLongClick(@NonNull TreeNode<PSObject> node) {
                PSObject obj = node.getSource();
                if (obj.isDirectory() || obj instanceof PSFile || obj instanceof PSZipEntry) {
                    menuManager.showMenuAt(structView, touchX, touchY, node);
                }
                return true;
            }
        });
        structView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                touchX = (int) event.getRawX();
                touchY = (int) event.getRawY();
                return false;
            }
        });

        viewModel.fileOperationLoading.observe((LifecycleOwner) getActivity(), value -> {
            if (value) {
                maskView.start();
            } else {
                maskView.finish();
            }
        });
        viewModel.fileOperationMessage.observe((LifecycleOwner) getActivity(), s -> {
            maskView.setMessage(s);
        });
    }

    private void openPSObject(PSObject psObject) {
        if (psObject == null) {
            return;
        }
        if (psObject instanceof PSNavigation) {
            openPSNavigation((PSNavigation) psObject);
        } else {
            determineOpenPSObject(psObject);
        }
    }

    private void openPSNavigation(PSNavigation navigation) {
        Window window = getData(DomainDataKeys.WINDOWS).openWindow(navigation.getVirtualFile());
        if (window instanceof Editable) {
            Position position = navigation.getPosition();
            ((Editable) window).gotoPosition(position.line, position.character);
        }
        ((Domain) getContext()).closeArea(PageAnchor.LEFT);
    }

    private void loadProjectStructure() {
        ProjectManager<?> projectManager = getProjectFramework().getActiveManager();
        if (projectManager == null) {
            return;
        }
        ProjectFileManager<?> fileManager = projectManager.getFileManager();
        List<TreeNode<PSObject>> roots = fileManager.getStructureRoots(
                TypeUtils.cast(getProjectFramework().getActiveProject())
        );
        if (roots == null) {
            return;
        }
        structView.updateRootNodes(roots);
    }

    @Override
    public void determineOpenPSObject(PSObject psObject) {
        String suffix = FileUtils.getFileExtension(psObject.getName());
        List<PSObjectOpeningOption> options = fileExtender.getPSObjectOpeningOptions(suffix);
        if (options == null || options.isEmpty()) {
            return;
        }
        if (options.size() == 1) {
            options.get(0).open(psObject);
            ((Domain) getContext()).closeArea(PageAnchor.LEFT);
        } else {
            QiBottomListDialog dialog = QiBottomListDialog.make(getContext());
            dialog.setTitle(R.string.dialog_title_file_open);
            dialog.setContentItems(options, PSObjectOpeningOption::getName,
                    (parent, view, position, id) -> {
                        options.get(position).open(psObject);
                        ((Domain) getContext()).closeArea(PageAnchor.LEFT);
                        dialog.dismiss();
                    });
        }
    }

    @Override
    public void expandPath(String path) {
        structView.expandPath(path);
    }

    @Override
    public void foldPath(String path) {
        structView.foldPath(path);
    }

    @Override
    public void notifyDelete(TreeNode<PSObject> node) {
        structView.notifyDelete(node);
    }

    @Override
    public void notifyDeleteChild(TreeNode<PSObject> node, TreeNode<PSObject> child) {
        structView.notifyDeleteChild(node, child);
    }

    @Override
    public void notifyDeleteChild(TreeNode<PSObject> node, PSObject object) {
        structView.notifyDeleteChild(node, object);
    }

    @Override
    public void notifyAddChild(TreeNode<PSObject> node, PSObject object) {
        structView.notifyAddChild(node, object);
    }

    @Override
    public void forceRefresh(TreeNode<PSObject> node) {
        structView.forceRefresh(node);
    }

    @Override
    public TreeNode<PSObject> getNodeByPath(String path) {
        return structView.findNodeByPath(path);
    }

    @Override
    public void updateRootNodes(List<TreeNode<PSObject>> rootNodes) {
        structView.updateRootNodes(rootNodes);
    }

    @Override
    public void addRootNode(TreeNode<PSObject> rootNode) {
        structView.addRootNode(rootNode);
    }

    @Override
    public void updateData() {
        structView.updateData();
    }

    /*private void addFileChangeWatcher(Project project) {
        try {
            this.watcherId = JNotify.addWatch(project.getProjectDir().getPath(), JNotify.FILE_ANY, true, new JNotifyListener() {
                @Override
                public void fileCreated(int wd, String rootPath, String name) {
                    useFileChangedNode(rootPath, name, (node, file) -> {
                        PSFile psFile = new PSFile(file);
                        structView.notifyAddChild(node, psFile);

                        getFramework().dispatchEvent(ProjectEventKeys.FILE, event -> {
                            event.afterCreation(node.getSource().getVirtualFile(), psFile.getVirtualFile());
                        });
                    });
                }

                @Override
                public void fileDeleted(int wd, String rootPath, String name) {
                    useFileChangedNode(rootPath, name, (node, file) -> {
                        PSFile psFile = new PSFile(file);
                        structView.notifyDeleteChild(node, psFile);

                        getFramework().dispatchEvent(ProjectEventKeys.FILE, event -> {
                            event.afterDeletion(psFile.getVirtualFile());
                        });
                    });
                }

                @Override
                public void fileModified(int wd, String rootPath, String name) {
                    *//*Windows windows = Platform.getData(DomainDataKeys.WINDOWS);
                    VirtualFile file = new LocalVirtualFile(rootPath + "/" + name);
                    Window window = windows.findWindow(file);
                    if (window != null) {
                        // 再次打开一遍文件
                        structView.post(() -> {
                            window.openVirtualFile(file);
                        });
                    }*//*
                }

                @Override
                public void fileRenamed(int wd, String rootPath, String oldName, String newName) {
                    useFileChangedNode(rootPath, oldName, (node, file) -> {
                        VirtualFile oldFile = new LocalVirtualFile(rootPath + "/" + oldName);
                        VirtualFile newFile = new LocalVirtualFile(rootPath + "/" + newName);

                        getFramework().dispatchEvent(ProjectEventKeys.FILE, event -> {
                            event.afterRenaming(oldFile, newFile);
                        });
                        structView.forceRefresh(node);
                    });
                }
            });
        } catch (JNotifyException e) {
            e.printStackTrace();
        }
    }

    private void useFileChangedNode(String rootPath, String name,
                                    Consumer2<TreeNode<PSObject>, File> consumer) {
        String newFilePath = rootPath + "/" + name;
        String newFileParent = PathUtils.getParentPath(newFilePath);
        String nodePath = Platform.getProject().getName()
                + "/" + Platform.getProject().relativePath(newFileParent);
        TreeNode<PSObject> node = structView.findNodeByPath(nodePath);
        if (node != null) {
            File file = new File(newFilePath);
            structView.post(() -> {
                consumer.accept(node, file);
            });
        }
    }

    private ProjectFileEvent projectFileEvent = new ProjectFileEvent() {
        @Override
        public void beforeRenaming(VirtualFile virtualFile) {
            JNotify.disable();
        }

        @Override
        public void afterRenaming(VirtualFile oldVirtualFile, VirtualFile newVirtualFile) {
            JNotify.enable();
        }

        @Override
        public void beforeCreation(VirtualFile parent, String filename) {
            JNotify.disable();
        }

        @Override
        public void afterCreation(VirtualFile parent, VirtualFile virtualFile) {
            JNotify.enable();
        }

        @Override
        public void beforeDeletion(VirtualFile virtualFile) {
            JNotify.disable();
        }

        @Override
        public void afterDeletion(VirtualFile virtualFile) {
            JNotify.enable();
        }
    };*/
}
