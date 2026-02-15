package com.equation.solver.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Domain model representing a stored algebraic equation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Equation {
    private String equationId;
    private String originalEquation;
    private TreeNode postfixTree;

    public Equation(String equationId, String originalEquation) {
        this.equationId = equationId;
        this.originalEquation = originalEquation;
    }
}
