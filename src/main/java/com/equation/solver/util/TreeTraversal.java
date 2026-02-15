package com.equation.solver.util;

import com.equation.solver.exception.EvaluationException;
import com.equation.solver.model.TreeNode;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Utility class for traversing and evaluating expression trees.
 */
@Component
public class TreeTraversal {

    /**
     * Convert a postfix tree back to infix notation.
     *
     * @param root the root node of the tree
     * @return infix representation of the equation
     */
    public String toInfix(TreeNode root) {
        if (root == null) {
            return "";
        }

        if (root.isLeaf()) {
            return root.getValue();
        }

        String left = toInfix(root.getLeft());
        String right = toInfix(root.getRight());
        String operator = root.getValue();

        // Add parentheses for clarity in complex expressions
        if (needsParentheses(root.getLeft(), root)) {
            left = "(" + left + ")";
        }
        if (needsParentheses(root.getRight(), root)) {
            right = "(" + right + ")";
        }

        return left + " " + operator + " " + right;
    }

    /**
     * Evaluate the expression tree with given variable values.
     *
     * @param root      the root node of the tree
     * @param variables map of variable names to values
     * @return the computed result
     */
    public double evaluate(TreeNode root, Map<String, Double> variables) {
        if (root == null) {
            throw new EvaluationException("Cannot evaluate null tree node");
        }

        // If it's a number, parse and return it
        if (root.getType() == TreeNode.NodeType.NUMBER) {
            try {
                return Double.parseDouble(root.getValue());
            } catch (NumberFormatException e) {
                throw new EvaluationException("Invalid number format: " + root.getValue());
            }
        }

        // If it's a variable, look up its value
        if (root.getType() == TreeNode.NodeType.VARIABLE) {
            String varName = root.getValue();
            if (!variables.containsKey(varName)) {
                throw new EvaluationException("Missing value for variable: " + varName);
            }
            return variables.get(varName);
        }

        // If it's an operator, recursively evaluate left and right subtrees
        if (root.getType() == TreeNode.NodeType.OPERATOR) {
            double leftValue = evaluate(root.getLeft(), variables);
            double rightValue = evaluate(root.getRight(), variables);

            return applyOperator(root.getValue(), leftValue, rightValue);
        }

        throw new EvaluationException("Unknown node type: " + root.getType());
    }

    /**
     * Apply the operator to two operands.
     *
     * @param operator   the operator symbol
     * @param leftValue  left operand value
     * @param rightValue right operand value
     * @return result of the operation
     */
    private double applyOperator(String operator, double leftValue, double rightValue) {
        return switch (operator) {
            case "+" -> leftValue + rightValue;
            case "-" -> leftValue - rightValue;
            case "*" -> leftValue * rightValue;
            case "/" -> {
                if (rightValue == 0) {
                    throw new EvaluationException("Division by zero");
                }
                yield leftValue / rightValue;
            }
            case "^" -> Math.pow(leftValue, rightValue);
            default -> throw new EvaluationException("Unknown operator: " + operator);
        };
    }

    /**
     * Determine if a child node needs parentheses based on operator precedence.
     *
     * @param child  the child node
     * @param parent the parent node
     * @return true if parentheses are needed
     */
    private boolean needsParentheses(TreeNode child, TreeNode parent) {
        if (child == null || !child.isOperator()) {
            return false;
        }

        String childOp = child.getValue();
        String parentOp = parent.getValue();

        int childPrecedence = getOperatorPrecedence(childOp);
        int parentPrecedence = getOperatorPrecedence(parentOp);

        // Add parentheses if child has lower precedence
        if (childPrecedence < parentPrecedence) {
            return true;
        }

        // For same precedence, add parentheses for right child of non-associative operators
        if (childPrecedence == parentPrecedence && child == parent.getRight()) {
            return isNonAssociative(parentOp);
        }

        return false;
    }

    private int getOperatorPrecedence(String operator) {
        return switch (operator) {
            case "+", "-" -> 1;
            case "*", "/" -> 2;
            case "^" -> 3;
            default -> 0;
        };
    }

    private boolean isNonAssociative(String operator) {
        return operator.equals("-") || operator.equals("/") || operator.equals("^");
    }
}
