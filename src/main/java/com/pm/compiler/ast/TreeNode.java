package com.pm.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class TreeNode {
    private final NodeType type;
    private final String value;

    private TreeNode sibling;
    private List<TreeNode> children;

    public TreeNode(NodeType type) {
        this.type = type;
        this.value = "";
    }

    public TreeNode(NodeType type, String value) {
        this.type = type;
        this.value = value;
        this.children = new ArrayList<>();
    }

    public void addChild(TreeNode child){
        this.children.add(child);
    }

    public void setSibling(TreeNode sibling) {
        this.sibling = sibling;
    }

    public NodeType getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public List<TreeNode> getChildren() {
        return List.copyOf(children);
    }

    public TreeNode getSibling() {
        return sibling;
    }
}
