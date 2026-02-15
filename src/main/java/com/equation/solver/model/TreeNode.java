package com.equation.solver.model;

import lombok.Data;

/**
 * Represents a node in the postfix expression tree.
 * Operators are parent nodes with left and right children.
 * Operands (numbers and variables) are leaf nodes.
 */
@Data
public class TreeNode {
    private String value;
    private TreeNode left;
    private TreeNode right;
    private NodeType type;

    public TreeNode(String value, NodeType type) {
        this.value = value;
        this.type = type;
    }

    public boolean isOperator() {
        return type == NodeType.OPERATOR;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    public enum NodeType {
        OPERATOR,
        NUMBER,
        VARIABLE
    }
}
