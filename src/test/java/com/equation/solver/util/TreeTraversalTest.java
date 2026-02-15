package com.equation.solver.util;

import com.equation.solver.exception.EvaluationException;
import com.equation.solver.model.TreeNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TreeTraversal.
 */
class TreeTraversalTest {

    private TreeTraversal treeTraversal;
    private ExpressionParser parser;

    @BeforeEach
    void setUp() {
        treeTraversal = new TreeTraversal();
        parser = new ExpressionParser();
    }

    @Test
    @DisplayName("Should convert tree to infix notation")
    void testToInfix() {
        TreeNode tree = parser.parseToTree("3x + 2y");
        String infix = treeTraversal.toInfix(tree);
        
        assertNotNull(infix);
        assertTrue(infix.contains("+"));
    }

    @Test
    @DisplayName("Should evaluate simple addition")
    void testEvaluateAddition() {
        TreeNode tree = parser.parseToTree("x + y");
        Map<String, Double> variables = Map.of("x", 2.0, "y", 3.0);
        
        double result = treeTraversal.evaluate(tree, variables);
        
        assertEquals(5.0, result, 0.001);
    }

    @Test
    @DisplayName("Should evaluate equation from assignment example")
    void testEvaluateAssignmentExample() {
        TreeNode tree = parser.parseToTree("3x + 2y - z");
        Map<String, Double> variables = Map.of("x", 2.0, "y", 3.0, "z", 1.0);
        
        double result = treeTraversal.evaluate(tree, variables);
        
        // 3*2 + 2*3 - 1 = 6 + 6 - 1 = 11
        assertEquals(11.0, result, 0.001);
    }

    @Test
    @DisplayName("Should evaluate multiplication")
    void testEvaluateMultiplication() {
        TreeNode tree = parser.parseToTree("3 * x");
        Map<String, Double> variables = Map.of("x", 4.0);
        
        double result = treeTraversal.evaluate(tree, variables);
        
        assertEquals(12.0, result, 0.001);
    }

    @Test
    @DisplayName("Should evaluate division")
    void testEvaluateDivision() {
        TreeNode tree = parser.parseToTree("x / y");
        Map<String, Double> variables = Map.of("x", 10.0, "y", 2.0);
        
        double result = treeTraversal.evaluate(tree, variables);
        
        assertEquals(5.0, result, 0.001);
    }

    @Test
    @DisplayName("Should evaluate exponentiation")
    void testEvaluateExponentiation() {
        TreeNode tree = parser.parseToTree("x^2 + y^2");
        Map<String, Double> variables = Map.of("x", 3.0, "y", 4.0);
        
        double result = treeTraversal.evaluate(tree, variables);
        
        // 3^2 + 4^2 = 9 + 16 = 25
        assertEquals(25.0, result, 0.001);
    }

    @Test
    @DisplayName("Should throw exception for missing variable")
    void testMissingVariable() {
        TreeNode tree = parser.parseToTree("x + y");
        Map<String, Double> variables = Map.of("x", 2.0);
        
        assertThrows(EvaluationException.class, () -> {
            treeTraversal.evaluate(tree, variables);
        });
    }

    @Test
    @DisplayName("Should throw exception for division by zero")
    void testDivisionByZero() {
        TreeNode tree = parser.parseToTree("x / y");
        Map<String, Double> variables = Map.of("x", 10.0, "y", 0.0);
        
        assertThrows(EvaluationException.class, () -> {
            treeTraversal.evaluate(tree, variables);
        });
    }

    @Test
    @DisplayName("Should evaluate complex expression with parentheses")
    void testComplexExpression() {
        TreeNode tree = parser.parseToTree("(x + y) * z");
        Map<String, Double> variables = Map.of("x", 2.0, "y", 3.0, "z", 4.0);
        
        double result = treeTraversal.evaluate(tree, variables);
        
        // (2 + 3) * 4 = 20
        assertEquals(20.0, result, 0.001);
    }

    @Test
    @DisplayName("Should evaluate with decimal numbers")
    void testDecimalNumbers() {
        TreeNode tree = parser.parseToTree("x + 2.5");
        Map<String, Double> variables = Map.of("x", 3.5);
        
        double result = treeTraversal.evaluate(tree, variables);
        
        assertEquals(6.0, result, 0.001);
    }

    @Test
    @DisplayName("Should handle negative results")
    void testNegativeResults() {
        TreeNode tree = parser.parseToTree("x - y");
        Map<String, Double> variables = Map.of("x", 2.0, "y", 5.0);
        
        double result = treeTraversal.evaluate(tree, variables);
        
        assertEquals(-3.0, result, 0.001);
    }
}
