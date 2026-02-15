package com.equation.solver.controller;

import com.equation.solver.dto.*;
import com.equation.solver.service.EquationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for managing algebraic equations.
 * Provides endpoints for storing, retrieving, and evaluating equations.
 */
@RestController
@RequestMapping("/api/equations")
@RequiredArgsConstructor
@Slf4j
public class EquationController {

    private final EquationService equationService;

    /**
     * Store a new algebraic equation.
     *
     * @param request the equation to store
     * @return response with equation ID
     */
    @PostMapping("/store")
    public ResponseEntity<StoreEquationResponse> storeEquation(
            @Valid @RequestBody StoreEquationRequest request) {
        log.info("POST /api/equations/store - Request: {}", request);
        
        StoreEquationResponse response = equationService.storeEquation(request);
        
        log.info("POST /api/equations/store - Response: {}", response);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieve all stored equations.
     *
     * @return list of all equations
     */
    @GetMapping
    public ResponseEntity<EquationsListResponse> getAllEquations() {
        log.info("GET /api/equations");
        
        EquationsListResponse response = equationService.getAllEquations();
        
        log.info("GET /api/equations - Response: {} equations found", 
                response.getEquations().size());
        return ResponseEntity.ok(response);
    }

    /**
     * Evaluate a specific equation with provided variable values.
     *
     * @param equationId the equation ID
     * @param request    the variable values
     * @return evaluation result
     */
    @PostMapping("/{equationId}/evaluate")
    public ResponseEntity<EvaluateEquationResponse> evaluateEquation(
            @PathVariable String equationId,
            @Valid @RequestBody EvaluateEquationRequest request) {
        log.info("POST /api/equations/{}/evaluate - Request: {}", equationId, request);
        
        EvaluateEquationResponse response = equationService.evaluateEquation(equationId, request);
        
        log.info("POST /api/equations/{}/evaluate - Response: result = {}", 
                equationId, response.getResult());
        return ResponseEntity.ok(response);
    }
}
