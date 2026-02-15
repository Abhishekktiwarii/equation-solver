package com.equation.solver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Data Transfer Object for evaluating equation response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvaluateEquationResponse {
    private String equationId;
    private String equation;
    private Map<String, Double> variables;
    private double result;
}
