package com.equation.solver.util;

import com.equation.solver.exception.InvalidEquationException;
import com.equation.solver.model.TreeNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ExpressionParser.
 */
class ExpressionParserTest {

    private ExpressionParser parser;

    @BeforeEach
    void setUp() {
        parser = new ExpressionParser();
    }

    @Test
    @DisplayName("Should parse simple addition")
    void testSimpleAddition() {
        TreeNode tree = parser.parseToTree("x + y");
        
        assertNotNull(tree);
        assertEquals("+", tree.getValue());
        assertEquals("x", tree.getLeft().getValue());
        assertEquals("y", tree.getRight().getValue());
    }

    @Test
    @DisplayName("Should parse equation with coefficients")
    void testEquationWithCoefficients() {
        TreeNode tree = parser.parseToTree("3x + 2y");
        
        assertNotNull(tree);
        assertEquals("+", tree.getValue());
    }

    @Test
    @DisplayName("Should parse complex equation")
    void testComplexEquation() {
        TreeNode tree = parser.parseToTree("3x + 2y - z");
        
        assertNotNull(tree);
        assertEquals("-", tree.getValue());
    }

    @Test
    @DisplayName("Should parse equation with exponentiation")
    void testExponentiation() {
        TreeNode tree = parser.parseToTree("x^2 + y^2");
        
        assertNotNull(tree);
        assertEquals("+", tree.getValue());
    }

    @Test
    @DisplayName("Should parse equation with parentheses")
    void testParentheses() {
        TreeNode tree = parser.parseToTree("(x + y) * z");
        
        assertNotNull(tree);
        assertEquals("*", tree.getValue());
    }

    @Test
    @DisplayName("Should handle implicit multiplication")
    void testImplicitMultiplication() {
        TreeNode tree = parser.parseToTree("3x");
        
        assertNotNull(tree);
        assertEquals("*", tree.getValue());
        assertEquals("3", tree.getLeft().getValue());
        assertEquals("x", tree.getRight().getValue());
    }

    @Test
    @DisplayName("Should throw exception for empty equation")
    void testEmptyEquation() {
        assertThrows(InvalidEquationException.class, () -> {
            parser.parseToTree("");
        });
    }

    @Test
    @DisplayName("Should throw exception for null equation")
    void testNullEquation() {
        assertThrows(InvalidEquationException.class, () -> {
            parser.parseToTree(null);
        });
    }

    @Test
    @DisplayName("Should throw exception for mismatched parentheses")
    void testMismatchedParentheses() {
        assertThrows(InvalidEquationException.class, () -> {
            parser.parseToTree("(x + y");
        });

        assertThrows(InvalidEquationException.class, () -> {
            parser.parseToTree("x + y)");
        });
    }

    @Test
    @DisplayName("Should parse equation with negative numbers")
    void testNegativeNumbers() {
        TreeNode tree = parser.parseToTree("-x + y");
        
        assertNotNull(tree);
    }

    @Test
    @DisplayName("Should parse equation with decimal numbers")
    void testDecimalNumbers() {
        TreeNode tree = parser.parseToTree("3.5x + 2.1y");
        
        assertNotNull(tree);
    }

    @Test
    @DisplayName("Should parse nested parentheses")
    void testNestedParentheses() {
        TreeNode tree = parser.parseToTree("((x + y) * z) - w");
        
        assertNotNull(tree);
        assertEquals("-", tree.getValue());
    }

    @Test
    @DisplayName("Should respect operator precedence")
    void testOperatorPrecedence() {
        TreeNode tree = parser.parseToTree("x + y * z");
        
        assertNotNull(tree);
        assertEquals("+", tree.getValue());
        assertEquals("x", tree.getLeft().getValue());
        assertEquals("*", tree.getRight().getValue());
    }
}
