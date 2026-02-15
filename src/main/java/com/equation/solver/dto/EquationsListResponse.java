package com.equation.solver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Data Transfer Object for retrieving all equations response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquationsListResponse {
    private List<EquationInfo> equations;
}
