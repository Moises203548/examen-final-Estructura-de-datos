package co.edu.udec.streaming.tree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Nodo de un árbol general: un padre y una cantidad variable de hijos. */
public class TreeNode<T> {
    private final String id;
    private T data;
    private TreeNode<T> parent;
    private final List<TreeNode<T>> children = new ArrayList<>();

    public TreeNode(String id, T data) {
        this.id = id;
        this.data = data;
    }

    public String getId() { return id; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public TreeNode<T> getParent() { return parent; }
    void setParent(TreeNode<T> parent) { this.parent = parent; }
    public List<TreeNode<T>> getChildren() { return Collections.unmodifiableList(children); }
    List<TreeNode<T>> childrenInternal() { return children; }
    public boolean isLeaf() { return children.isEmpty(); }
}
