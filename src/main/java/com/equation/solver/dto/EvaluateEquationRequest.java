package com.equation.solver.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Data Transfer Object for evaluating equation request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvaluateEquationRequest {
    
    @NotNull(message = "Variables map cannot be null")
    private Map<String, Double> variables;
}
