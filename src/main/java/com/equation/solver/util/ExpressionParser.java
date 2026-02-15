package com.equation.solver.util;

import com.equation.solver.exception.InvalidEquationException;
import com.equation.solver.model.TreeNode;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for parsing algebraic equations into postfix notation
 * and constructing expression trees.
 */
@Component
public class ExpressionParser {

    private static final Set<String> OPERATORS = Set.of("+", "-", "*", "/", "^");
    private static final Map<String, Integer> PRECEDENCE = Map.of(
            "+", 1,
            "-", 1,
            "*", 2,
            "/", 2,
            "^", 3
    );

    /**
     * Parse an infix equation string into a postfix expression tree.
     *
     * @param equation the infix equation string
     * @return root node of the expression tree
     */
    public TreeNode parseToTree(String equation) {
        if (equation == null || equation.trim().isEmpty()) {
            throw new InvalidEquationException("Equation cannot be empty");
        }

        List<String> tokens = tokenize(equation);
        validateTokens(tokens);
        List<String> postfix = infixToPostfix(tokens);
        return buildTree(postfix);
    }

    /**
     * Tokenize the equation string into numbers, variables, and operators.
     *
     * @param equation the equation string
     * @return list of tokens
     */
    private List<String> tokenize(String equation) {
        List<String> tokens = new ArrayList<>();
        // Remove all whitespace
        equation = equation.replaceAll("\\s+", "");

        // Pattern to match: numbers (with decimals), variables, operators, parentheses
        Pattern pattern = Pattern.compile("(\\d+\\.?\\d*|[a-zA-Z]+|[+\\-*/^()]|)");
        Matcher matcher = pattern.matcher(equation);

        String lastToken = null;
        while (matcher.find()) {
            String token = matcher.group();
            if (token.isEmpty()) continue;

            // Handle implicit multiplication (e.g., "3x" -> "3 * x", "2(x+1)" -> "2 * (x+1)")
            if (lastToken != null) {
                boolean lastIsNumberOrVariable = isNumber(lastToken) || isVariable(lastToken) || lastToken.equals(")");
                boolean currentIsNumberOrVariable = isNumber(token) || isVariable(token) || token.equals("(");
                
                if (lastIsNumberOrVariable && currentIsNumberOrVariable) {
                    tokens.add("*");
                }
            }

            tokens.add(token);
            lastToken = token;
        }

        return tokens;
    }

    /**
     * Validate tokens for correct syntax.
     *
     * @param tokens list of tokens
     */
    private void validateTokens(List<String> tokens) {
        if (tokens.isEmpty()) {
            throw new InvalidEquationException("Equation has no valid tokens");
        }

        int parenthesesCount = 0;
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);

            if (token.equals("(")) {
                parenthesesCount++;
            } else if (token.equals(")")) {
                parenthesesCount--;
                if (parenthesesCount < 0) {
                    throw new InvalidEquationException("Mismatched parentheses: too many closing parentheses");
                }
            }

            // Check for consecutive operators (except unary minus)
            if (i > 0 && isOperator(token) && isOperator(tokens.get(i - 1))) {
                if (!(token.equals("-") || token.equals("+"))) {
                    throw new InvalidEquationException("Invalid syntax: consecutive operators");
                }
            }
        }

        if (parenthesesCount != 0) {
            throw new InvalidEquationException("Mismatched parentheses: unclosed parentheses");
        }
    }

    /**
     * Convert infix notation to postfix notation using Shunting Yard algorithm.
     *
     * @param tokens list of infix tokens
     * @return list of postfix tokens
     */
    private List<String> infixToPostfix(List<String> tokens) {
        List<String> output = new ArrayList<>();
        Stack<String> operatorStack = new Stack<>();

        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);

            if (isNumber(token) || isVariable(token)) {
                output.add(token);
            } else if (token.equals("(")) {
                operatorStack.push(token);
            } else if (token.equals(")")) {
                while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
                    output.add(operatorStack.pop());
                }
                if (!operatorStack.isEmpty()) {
                    operatorStack.pop(); // Remove the '('
                }
            } else if (isOperator(token)) {
                // Handle unary minus
                if (token.equals("-") && (i == 0 || tokens.get(i - 1).equals("(") || isOperator(tokens.get(i - 1)))) {
                    output.add("0"); // Add 0 before unary minus to make it binary
                }

                while (!operatorStack.isEmpty() && 
                       !operatorStack.peek().equals("(") &&
                       getPrecedence(operatorStack.peek()) >= getPrecedence(token)) {
                    output.add(operatorStack.pop());
                }
                operatorStack.push(token);
            }
        }

        while (!operatorStack.isEmpty()) {
            String op = operatorStack.pop();
            if (op.equals("(") || op.equals(")")) {
                throw new InvalidEquationException("Mismatched parentheses");
            }
            output.add(op);
        }

        return output;
    }

    /**
     * Build an expression tree from postfix notation.
     *
     * @param postfix list of postfix tokens
     * @return root node of the expression tree
     */
    private TreeNode buildTree(List<String> postfix) {
        if (postfix.isEmpty()) {
            throw new InvalidEquationException("Cannot build tree from empty postfix expression");
        }

        Stack<TreeNode> stack = new Stack<>();

        for (String token : postfix) {
            if (isOperator(token)) {
                if (stack.size() < 2) {
                    throw new InvalidEquationException("Invalid expression: not enough operands for operator " + token);
                }
                TreeNode right = stack.pop();
                TreeNode left = stack.pop();
                
                TreeNode operatorNode = new TreeNode(token, TreeNode.NodeType.OPERATOR);
                operatorNode.setLeft(left);
                operatorNode.setRight(right);
                stack.push(operatorNode);
            } else if (isNumber(token)) {
                stack.push(new TreeNode(token, TreeNode.NodeType.NUMBER));
            } else if (isVariable(token)) {
                stack.push(new TreeNode(token, TreeNode.NodeType.VARIABLE));
            } else {
                throw new InvalidEquationException("Unknown token: " + token);
            }
        }

        if (stack.size() != 1) {
            throw new InvalidEquationException("Invalid expression: too many operands");
        }

        return stack.pop();
    }

    private boolean isOperator(String token) {
        return OPERATORS.contains(token);
    }

    private boolean isNumber(String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isVariable(String token) {
        return token.matches("[a-zA-Z]+");
    }

    private int getPrecedence(String operator) {
        return PRECEDENCE.getOrDefault(operator, 0);
    }
}
