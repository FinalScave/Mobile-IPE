package com.qiplat.open.ui.widget.tree;

import androidx.core.util.Consumer;
import androidx.core.util.Predicate;

import java.util.ArrayList;
import java.util.List;

/**
 * 树形图数据结构
 * 本数据结构提供树形图快速转换为线性结构的功能
 * @author Scave
 */
public class TreeNode<T> {

    private T source;
    private int depth;
    private boolean isExpanded;
    private TreeNode<T> parent;
    private List<TreeNode<T>> children;

    public TreeNode() {
    }

    public TreeNode(T source) {
        this.source = source;
    }

    public boolean isRoot() {
        return parent == null;
    }

    public boolean isLeaf() {
        return children == null || children.isEmpty();
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public boolean isExpanded() {
        return isExpanded;
    }
    
    public void setExpanded(boolean expanded) {
        this.isExpanded = expanded;
    }

    public T getSource() {
        return source;
    }

    public void setSource(T source) {
        this.source = source;
    }

    public TreeNode<T> getParent() {
        return parent;
    }

    public void setParent(TreeNode<T> parent) {
        this.parent = parent;
    }
    
    public List<TreeNode<T>> getChildren() {
        return children;
    }

    public TreeNode<T> getChild(int index) {
        return children.get(index);
    }
    
    public void addChild(TreeNode<T> childNode) {
        if (children == null) {
            children = new ArrayList<>();
        }
        childNode.depth = this.depth + 1;
        childNode.parent = this;
        this.children.add(childNode);
    }

    public void addChildAt(int index, TreeNode<T> childNode) {
        if (children == null) {
            index = 0;
            children = new ArrayList<>();
        }
        childNode.depth = this.depth + 1;
        childNode.parent = this;
        this.children.add(index, childNode);
    }

    public void expand() {
        this.isExpanded = true;
    }

    public void expandAll() {
        accept(node -> {
            node.isExpanded = true;
        });
    }

    public void expandChain(Consumer<TreeNode<T>> prepareAction, Predicate<TreeNode<T>> predicate) {
        this.isExpanded = true;
        prepareAction.accept(this);
        if (children != null && children.size() == 1) {
            TreeNode<T> child = children.get(0);
            if (predicate == null || predicate.test(this)) {
                child.expandChain(prepareAction, predicate);
            }
        }
    }

    public void expandUpward() {
        acceptUpward(node -> {
            node.isExpanded = true;
        });
    }

    public void fold() {
        this.isExpanded = false;
        foldAll();
    }

    public void foldAll() {
        accept(node -> {
            node.isExpanded = false;
        });
    }

    public void removeChild(TreeNode<T> node) {
        children.remove(node);
    }

    public void removeAllChildren() {
        if (children != null) {
            /*for (TreeNode<T> child : children) {
                child.removeAllChildren();
            }*/
            children.clear();
            children = null;
        }
    }

    public void delete() {
        deleteAllChildren(this);
        if (parent != null) {
            parent.removeChild(this);
        }
    }

    private void deleteAllChildren(TreeNode<T> node) {
        if (node.children != null) {
            for (TreeNode<T> childNode : node.children) {
                childNode.deleteAllChildren(childNode);
            }
        }
        node.removeAllChildren();
    }

    public List<TreeNode<T>> toLinearList() {
        List<TreeNode<T>> list = new ArrayList<>();
        if (isRoot() || parent.isExpanded()) {
            list.add(this);
        }
        if (isExpanded && children != null) {
            for (TreeNode<T> childNode : children) {
                list.addAll(childNode.toLinearList());
            }
        }
        return list;
    }

    public void accept(Visitor<T> visitor) {
        visitor.visitNode(this);
        if (children != null) {
            for (TreeNode<T> child : children) {
                child.accept(visitor);
            }
        }
    }

    public void acceptUpward(Visitor<T> visitor) {
        visitor.visitNode(this);
        if (parent != null) {
            parent.acceptUpward(visitor);
        }
    }

    public interface Visitor<T> {
        void visitNode(TreeNode<T> node);
    }
}
