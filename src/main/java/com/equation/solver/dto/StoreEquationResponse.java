package com.equation.solver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for storing equation response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoreEquationResponse {
    private String message;
    private String equationId;
}
