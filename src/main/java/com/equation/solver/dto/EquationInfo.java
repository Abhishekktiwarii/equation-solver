package com.equation.solver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for equation information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquationInfo {
    private String equationId;
    private String equation;
}
