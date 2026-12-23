package com.rapid.android.ui.widget.tree;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.api.component.widget.tree.PSObjectTreeView;
import com.rapid.api.component.widget.tree.StructureStates;
import com.rapid.api.project.structure.PSExpandableObject;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * 工程结构视图
 *
 * @author Scave
 */
public class ProjectStructureView extends ListView implements PSObjectTreeView {

    private final Context context;
    private OnNodeClickListener nodeClickListener;
    private OnNodeLongClickListener nodeLongClickListener;
    private NodeDataProvider nodeDataProvider;
    private ProjectTreeViewAdapter adapter;
    private List<TreeNode<PSObject>> rootNodes = new ArrayList<>();
    private final HashMap<PSObject, TreeNode<PSObject>> nodeCache = new HashMap<>();
    private boolean chainExpandingEnabled = true;

    private final static Comparator<PSObject> defaultComparator = new Comparator<PSObject>() {
        @Override
        public int compare(PSObject o1, PSObject o2) {
            return o1.compareTo(o2);
        }
    };

    public ProjectStructureView(Context context) {
        this(context, null);
    }

    public ProjectStructureView(Context context, AttributeSet attrs) {
        this(context, attrs, android.R.attr.listViewStyle);
    }

    public ProjectStructureView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView();
    }

    @Override
    public void setChainExpandingEnabled(boolean chainExpandingEnabled) {
        this.chainExpandingEnabled = chainExpandingEnabled;
    }

    @Override
    public void expandPath(String path) {
        TreeNode<PSObject> found = findNodeByPath(path);
        if (found != null) {
            found.expandUpward();
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void foldPath(String path) {
        TreeNode<PSObject> node = findNodeByPath(path);
        if (node != null) {
            node.foldAll();
            adapter.notifyDataSetChanged();
        }
    }

    @Nullable
    private TreeNode<PSObject> findChildNode(TreeNode<PSObject> parent, String name) {
        List<TreeNode<PSObject>> children = parent.getChildren();
        if (children != null) {
            for (TreeNode<PSObject> child : children) {
                if (child.getSource().getName().equals(name)) {
                    return child;
                }
            }
        }
        return null;
    }

    @Nullable
    private TreeNode<PSObject> findChildNode(TreeNode<PSObject> parent, PSObject object) {
        List<TreeNode<PSObject>> children = parent.getChildren();
        if (children != null) {
            for (TreeNode<PSObject> child : children) {
                if (child.getSource().equals(object)) {
                    return child;
                }
            }
        }
        return null;
    }

    @Override
    public void notifyDelete(TreeNode<PSObject> node) {
        node.delete();
        adapter.notifyDataSetChanged();
    }

    @Override
    public void notifyDeleteChild(TreeNode<PSObject> parent, PSObject object) {
        List<TreeNode<PSObject>> children = parent.getChildren();
        if (children == null) {
            return;
        }
        TreeNode<PSObject> node = findChildNode(parent, object);
        if (node != null) {
            parent.removeChild(node);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void notifyDeleteChild(TreeNode<PSObject> parent, TreeNode<PSObject> child) {
        List<TreeNode<PSObject>> children = parent.getChildren();
        if (children == null) {
            return;
        }
        parent.removeChild(child);
        adapter.notifyDataSetChanged();
    }

    @Override
    public void notifyAddChild(TreeNode<PSObject> parent, PSObject object) {
        TreeNode<PSObject> childNode = new TreeNode<>(object);
        notifyAddChild(parent, childNode);
    }

    @Override
    public void notifyAddChild(TreeNode<PSObject> parent, TreeNode<PSObject> child) {
        List<TreeNode<PSObject>> children = parent.getChildren();
        if (children == null || children.size() == 0 || !nodeDataProvider.sortChildren(parent)) {
            parent.addChild(child);
        } else {
            PSObject object = child.getSource();
            int size = children.size();
            int left = 0, right = size;
            while (left <= right) {
                int mid = (left + right) / 2;
                if (mid < 0 || mid >= size) {
                    left = mid;
                    break;
                }
                int cmp = object.compareTo(children.get(mid).getSource());
                if (cmp > 0) {
                    left = mid + 1;
                } else if (cmp < 0) {
                    right = mid - 1;
                } else {
                    left = mid;
                    break;
                }
            }
            left = Math.max(0, Math.min(size, left));
            parent.addChildAt(left, child);
        }
        nodeCache.put(child.getSource(), child);
        nodeDataProvider.prepare(child);
        adapter.notifyDataSetChanged();
    }

    @Override
    public TreeNode<PSObject> findNodeByPath(String path) {
        if (rootNodes == null || path == null || path.isEmpty()) {
            return null;
        }
        int index = path.indexOf('/');
        if (index == -1) {
            for (TreeNode<PSObject> rootNode : rootNodes) {
                if (rootNode.getSource().getName().equals(path)) {
                    ensureChildNodes(rootNode);
                    return rootNode;
                }
            }
            return null;
        } else {
            TreeNode<PSObject> curr = null;
            String[] names = path.split("/");
            for (TreeNode<PSObject> rootNode : rootNodes) {
                if (rootNode.getSource().getName().equals(names[0])) {
                    curr = rootNode;
                    ensureChildNodes(rootNode);
                }
            }
            if (curr == null) {
                return null;
            }
            for (int i = 1; i < names.length; i++) {
                TreeNode<PSObject> node = findChildNode(curr, names[i]);
                if (node == null) {
                    return null;
                } else {
                    curr = node;
                    ensureChildNodes(node);
                }
            }
            return curr;
        }
    }

    @Override
    public void forceRefresh(TreeNode<PSObject> node) {
        refreshRecursively(node);
        adapter.notifyDataSetChanged();
    }

    @Override
    public void updateRootNodes(List<TreeNode<PSObject>> rootNodes) {
        this.rootNodes.clear();
        this.rootNodes.addAll(rootNodes);
        adapter.notifyDataSetChanged();
        for (TreeNode<PSObject> rootNode : rootNodes) {
            nodeCache.put(rootNode.getSource(), rootNode);
        }
    }

    @Override
    public void addRootNode(TreeNode<PSObject> rootNode) {
        this.rootNodes.add(rootNode);
        adapter.notifyDataSetChanged();
        nodeCache.put(rootNode.getSource(), rootNode);
    }

    @Override
    public void updateData() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public StructureStates getStructureStates() {
        List<String> expandPaths = collectExpandedPaths();
        if (expandPaths == null) {
            return null;
        }
        int scrollPos = getFirstVisiblePosition();
        View firstView = getChildAt(0);
        int scrollTop = (firstView == null) ? 0 : firstView.getTop();
        StructureStates states = new StructureStates(expandPaths, scrollPos, scrollTop);
        return states;
    }

    /**
     * 切换节点折叠状态
     *
     * @param node 欲操作节点对象
     */
    public void toggleNodeState(TreeNode<PSObject> node) {
        boolean success = ensureChildNodes(node);
        if (!success) {
            return;
        }
        if (node.isExpanded()) {
            node.fold();
        } else {
            node.expand();
            //如果只有一个节点则继续展开
            if (chainExpandingEnabled) {
                node.expandChain(
                        this::ensureChildNodes,
                        visitedNode -> visitedNode.getSource() instanceof PSExpandableObject
                );
            }
        }
        adapter.notifyDataSetChanged();
    }

    public void setOnNodeBindListener(ProjectTreeViewAdapter.OnNodeBindListener listener) {
        adapter.setOnNodeBindListener(listener);
    }

    public void setOnNodeClickListener(OnNodeClickListener listener) {
        this.nodeClickListener = listener;
    }

    public void setOnNodeLongClickListener(OnNodeLongClickListener listener) {
        this.nodeLongClickListener = listener;
    }

    public void setNodeDataProvider(NodeDataProvider dataProvider) {
        this.nodeDataProvider = dataProvider;
    }

    private void initView() {
        this.adapter = new ProjectTreeViewAdapter(context, rootNodes);
        setAdapter(adapter);
        setDividerHeight(0);
        initEvent();
    }

    private void initEvent() {
        setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                TreeNode<PSObject> node = adapter.getItem(position);
                boolean expand = true;
                if (nodeClickListener != null) {
                    expand = nodeClickListener.onNodeClick(node);
                }
                if (expand) {
                    if (nodeDataProvider == null) {
                        return;
                    }
                    toggleNodeState(node);
                }
            }
        });

        setOnItemLongClickListener(new OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                TreeNode<PSObject> node = adapter.getItem(position);
                if (nodeLongClickListener != null) {
                    return nodeLongClickListener.onNodeLongClick(node);
                }
                return true;
            }
        });
    }

    private boolean ensureChildNodes(TreeNode<PSObject> node) {
        nodeDataProvider.prepare(node);
        if (!nodeDataProvider.isExpandable(node)) {
            return false;
        }
        if (!nodeDataProvider.useCache(node) || node.getChildren() == null) {
            node.removeAllChildren();
            List<? extends PSObject> children = nodeDataProvider.listChildren(node);
            if (children == null) {
                return false;
            }
            if (nodeDataProvider.sortChildren(node)) {
                Collections.sort(children, defaultComparator);
            }
            for (PSObject child : children) {
                TreeNode<PSObject> objectNode = new TreeNode<>(child);
                nodeDataProvider.prepare(objectNode);
                node.addChild(objectNode);
                nodeCache.put(child, objectNode);
            }
        }
        return true;
    }

    private void refreshRecursively(TreeNode<PSObject> node) {
        if (nodeDataProvider != null) {
            node.removeAllChildren();
            nodeDataProvider.prepare(node);
            if (!nodeDataProvider.isExpandable(node)) {
                return;
            }
            List<? extends PSObject> children = nodeDataProvider.listChildren(node);
            if (children == null) {
                return;
            }
            if (nodeDataProvider.sortChildren(node)) {
                Collections.sort(children, defaultComparator);
            }
            for (PSObject child : children) {
                TreeNode<PSObject> childNode;
                if (nodeCache.containsKey(child)) {
                    childNode = nodeCache.get(child);
                } else {
                    childNode = new TreeNode<>(child);
                }
                node.addChild(childNode);
                refreshRecursively(childNode);
            }
        }
    }

    private List<String> collectExpandedPaths() {
        if (rootNodes == null) {
            return null;
        }
        List<String> paths = new ArrayList<>();
        for (TreeNode<PSObject> rootNode : rootNodes) {
            List<TreeNode<PSObject>> children = rootNode.getChildren();
            if (children == null) {
                continue;
            }
            String path = rootNode.getSource().getName();
            collectExpandedPath(path, rootNode, paths);
        }
        return paths;
    }

    private void collectExpandedPath(String prefix, TreeNode<PSObject> node, List<String> paths) {
        boolean hasExpand = false;
        List<TreeNode<PSObject>> children = node.getChildren();
        if (children != null) {
            for (TreeNode<PSObject> child : children) {
                if (child.isExpanded() && !child.isLeaf()) {
                    hasExpand = true;
                    collectExpandedPath(prefix + "/" + child.getSource().getName(), child, paths);
                }
            }
        }
        if (!hasExpand) {
            paths.add(prefix);
        }
    }

    /**
     * 节点数据提供器接口
     */
    public interface NodeDataProvider {
        /**
         * 准备刷新工作
         *
         * @param node 当前节点对象
         */
        void prepare(@NonNull TreeNode<? extends PSObject> node);

        /**
         * 判断当前节点是否可展开
         *
         * @param node 节点对象
         * @return 返回真或假
         */
        boolean isExpandable(@NonNull TreeNode<? extends PSObject> node);

        /**
         * 判断当前节点是否使用缓存
         *
         * @param node 当前节点
         * @return 使用缓存返回true，否则返回false
         */
        boolean useCache(@NonNull TreeNode<? extends PSObject> node);

        /**
         * 判断是否对当前节点的子节点进行排序
         *
         * @param node 当前节点
         * @return 需要排序返回true，否则返回false
         */
        boolean sortChildren(@NonNull TreeNode<? extends PSObject> node);

        /**
         * 获取子对象集合
         *
         * @param node 当前节点
         * @return 子对象集合
         */
        List<? extends PSObject> listChildren(@NonNull TreeNode<? extends PSObject> node);
    }

    /**
     * 节点单击监听器
     */
    public interface OnNodeClickListener {
        /**
         * 节点被单击
         *
         * @param node 当前被单击节点
         * @return 是否展开列表
         */
        boolean onNodeClick(@NonNull TreeNode<PSObject> node);
    }


    /**
     * 节点长按监听器
     */
    public interface OnNodeLongClickListener {
        /**
         * 节点被长按
         *
         * @param node 当前被长按节点
         * @return 是否屏蔽默认处理事件
         */
        boolean onNodeLongClick(@NonNull TreeNode<PSObject> node);
    }
}
