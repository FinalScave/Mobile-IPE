package com.qiplat.open.ui.widget.tree;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qiplat.open.ui.widget.tree.adapter.TreeViewAdapter;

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
public class TreeView<T extends NodeSource> extends ListView {

    private final Context context;
    private OnNodeClickListener<T> nodeClickListener;
    private OnNodeLongClickListener<T> nodeLongClickListener;
    private NodeDataProvider<T> nodeDataProvider;
    private TreeViewAdapter<T> adapter;
    private List<TreeNode<T>> rootNodes;
    private NodeViewBinder<T> binder;
    private final HashMap<T, TreeNode<T>> nodeCache = new HashMap<>();
    private boolean chainExpandingEnabled = true;
    private final Comparator<T> defaultComparator = Comparable::compareTo;

    public TreeView(Context context) {
        this(context, null);
    }

    public TreeView(Context context, AttributeSet attrs) {
        this(context, attrs, android.R.attr.listViewStyle);
    }

    public TreeView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView();
    }

    public void setChainExpandingEnabled(boolean chainExpandingEnabled) {
        this.chainExpandingEnabled = chainExpandingEnabled;
    }

    public void expandPath(String path) {
        TreeNode<T> found = findNodeByPath(path);
        if (found != null) {
            found.expandUpward();
            adapter.notifyDataSetChanged();
        }
    }

    public void foldPath(String path) {
        TreeNode<T> node = findNodeByPath(path);
        if (node != null) {
            node.foldAll();
            adapter.notifyDataSetChanged();
        }
    }

    @Nullable
    private TreeNode<T> findChildNode(TreeNode<T> parent, String name) {
        List<TreeNode<T>> children = parent.getChildren();
        if (children != null) {
            for (TreeNode<T> child : children) {
                if (child.getSource().getName().equals(name)) {
                    return child;
                }
            }
        }
        return null;
    }

    @Nullable
    private TreeNode<T> findChildNode(TreeNode<T> parent, T source) {
        List<TreeNode<T>> children = parent.getChildren();
        if (children != null) {
            for (TreeNode<T> child : children) {
                if (child.getSource().equals(source)) {
                    return child;
                }
            }
        }
        return null;
    }

    public void notifyDelete(TreeNode<T> node) {
        node.delete();
        adapter.notifyDataSetChanged();
    }

    public void notifyDeleteChild(TreeNode<T> parent, T source) {
        List<TreeNode<T>> children = parent.getChildren();
        if (children == null) {
            return;
        }
        TreeNode<T> node = findChildNode(parent, source);
        if (node != null) {
            parent.removeChild(node);
        }
        adapter.notifyDataSetChanged();
    }

    public void notifyDeleteChild(TreeNode<T> parent, TreeNode<T> child) {
        List<TreeNode<T>> children = parent.getChildren();
        if (children == null) {
            return;
        }
        parent.removeChild(child);
        adapter.notifyDataSetChanged();
    }

    public void notifyAddChild(TreeNode<T> parent, T object) {
        TreeNode<T> childNode = new TreeNode<>(object);
        notifyAddChild(parent, childNode);
    }

    public void notifyAddChild(TreeNode<T> parent, TreeNode<T> child) {
        List<TreeNode<T>> children = parent.getChildren();
        if (children == null || children.size() == 0 || !nodeDataProvider.sortChildren(parent)) {
            parent.addChild(child);
        } else {
            T object = child.getSource();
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

    public TreeNode<T> findNodeByPath(String path) {
        if (rootNodes == null || path == null || path.isEmpty()) {
            return null;
        }
        int index = path.indexOf('/');
        if (index == -1) {
            for (TreeNode<T> rootNode : rootNodes) {
                if (rootNode.getSource().getName().equals(path)) {
                    ensureChildNodes(rootNode);
                    return rootNode;
                }
            }
            return null;
        } else {
            TreeNode<T> curr = null;
            String[] names = path.split("/");
            for (TreeNode<T> rootNode : rootNodes) {
                if (rootNode.getSource().getName().equals(names[0])) {
                    curr = rootNode;
                    ensureChildNodes(rootNode);
                }
            }
            if (curr == null) {
                return null;
            }
            for (int i = 1; i < names.length; i++) {
                TreeNode<T> node = findChildNode(curr, names[i]);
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

    public void forceRefresh(TreeNode<T> node) {
        refreshRecursively(node);
        adapter.notifyDataSetChanged();
    }

    public void updateRootNodes(List<TreeNode<T>> rootNodes) {
        this.rootNodes = rootNodes;
        if (adapter == null) {
            this.adapter = new TreeViewAdapter<>(context, rootNodes, binder);
            setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
        for (TreeNode<T> rootNode : rootNodes) {
            nodeCache.put(rootNode.getSource(), rootNode);
        }
    }

    public void addRootNode(TreeNode<T> rootNode) {
        this.rootNodes.add(rootNode);
        adapter.notifyDataSetChanged();
        nodeCache.put(rootNode.getSource(), rootNode);
    }

    public void updateData() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    /**
     * 切换节点折叠状态
     *
     * @param node 欲操作节点对象
     */
    public void toggleNodeState(TreeNode<T> node) {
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
                node.expandChain(this::ensureChildNodes, null);
            }
        }
        adapter.notifyDataSetChanged();
    }

    public void setNodeViewBinder(NodeViewBinder<T> binder) {
        adapter.setViewBinder(binder);
        updateData();
    }

    public void setOnNodeClickListener(OnNodeClickListener<T> listener) {
        this.nodeClickListener = listener;
    }

    public void setOnNodeLongClickListener(OnNodeLongClickListener<T> listener) {
        this.nodeLongClickListener = listener;
    }

    public void setNodeDataProvider(NodeDataProvider<T> dataProvider) {
        this.nodeDataProvider = dataProvider;
    }

    private void initView() {
        setDividerHeight(0);
        this.binder = new DefaultNodeViewBinder<>(context);
        initEvent();
    }

    private void initEvent() {
        setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                TreeNode<T> node = adapter.getItem(position);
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
                TreeNode<T> node = adapter.getItem(position);
                if (nodeLongClickListener != null) {
                    return nodeLongClickListener.onNodeLongClick(node);
                }
                return true;
            }
        });
    }

    private boolean ensureChildNodes(TreeNode<T> node) {
        nodeDataProvider.prepare(node);
        if (!nodeDataProvider.isExpandable(node)) {
            return false;
        }
        if (!nodeDataProvider.useCache(node) || node.getChildren() == null) {
            node.removeAllChildren();
            List<? extends T> children = nodeDataProvider.listChildren(node);
            if (children == null) {
                return false;
            }
            if (nodeDataProvider.sortChildren(node)) {
                Collections.sort(children, defaultComparator);
            }
            for (T child : children) {
                TreeNode<T> objectNode = new TreeNode<>(child);
                nodeDataProvider.prepare(objectNode);
                node.addChild(objectNode);
                nodeCache.put(child, objectNode);
            }
        }
        return true;
    }

    private void refreshRecursively(TreeNode<T> node) {
        if (nodeDataProvider != null) {
            node.removeAllChildren();
            nodeDataProvider.prepare(node);
            if (!nodeDataProvider.isExpandable(node)) {
                return;
            }
            List<? extends T> children = nodeDataProvider.listChildren(node);
            if (children == null) {
                return;
            }
            if (nodeDataProvider.sortChildren(node)) {
                Collections.sort(children, defaultComparator);
            }
            for (T child : children) {
                TreeNode<T> childNode;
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
        for (TreeNode<T> rootNode : rootNodes) {
            List<TreeNode<T>> children = rootNode.getChildren();
            if (children == null) {
                continue;
            }
            String path = rootNode.getSource().getName();
            collectExpandedPath(path, rootNode, paths);
        }
        return paths;
    }

    private void collectExpandedPath(String prefix, TreeNode<T> node, List<String> paths) {
        boolean hasExpand = false;
        List<TreeNode<T>> children = node.getChildren();
        if (children != null) {
            for (TreeNode<T> child : children) {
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
    public interface NodeDataProvider<T> {
        /**
         * 准备刷新工作
         *
         * @param node 当前节点对象
         */
        void prepare(@NonNull TreeNode<? extends T> node);

        /**
         * 判断当前节点是否可展开
         *
         * @param node 节点对象
         * @return 返回真或假
         */
        boolean isExpandable(@NonNull TreeNode<? extends T> node);

        /**
         * 判断当前节点是否使用缓存
         *
         * @param node 当前节点
         * @return 使用缓存返回true，否则返回false
         */
        boolean useCache(@NonNull TreeNode<? extends T> node);

        /**
         * 判断是否对当前节点的子节点进行排序
         *
         * @param node 当前节点
         * @return 需要排序返回true，否则返回false
         */
        boolean sortChildren(@NonNull TreeNode<? extends T> node);

        /**
         * 获取子对象集合
         *
         * @param node 当前节点
         * @return 子对象集合
         */
        List<? extends T> listChildren(@NonNull TreeNode<? extends T> node);
    }

    /**
     * 节点单击监听器
     */
    public interface OnNodeClickListener<T> {
        /**
         * 节点被单击
         *
         * @param node 当前被单击节点
         * @return 是否展开列表
         */
        boolean onNodeClick(@NonNull TreeNode<T> node);
    }


    /**
     * 节点长按监听器
     */
    public interface OnNodeLongClickListener<T> {
        /**
         * 节点被长按
         *
         * @param node 当前被长按节点
         * @return 是否屏蔽默认处理事件
         */
        boolean onNodeLongClick(@NonNull TreeNode<T> node);
    }
}
