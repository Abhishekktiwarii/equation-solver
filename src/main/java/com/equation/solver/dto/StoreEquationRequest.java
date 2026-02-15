package com.equation.solver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for storing equation request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoreEquationRequest {
    
    @NotBlank(message = "Equation cannot be blank")
    private String equation;
}
