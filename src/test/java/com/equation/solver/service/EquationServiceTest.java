package com.equation.solver.service;

import com.equation.solver.dto.*;
import com.equation.solver.exception.EquationNotFoundException;
import com.equation.solver.repository.InMemoryEquationRepository;
import com.equation.solver.util.ExpressionParser;
import com.equation.solver.util.TreeTraversal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for EquationService.
 */
class EquationServiceTest {

    private EquationService equationService;
    private InMemoryEquationRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEquationRepository();
        ExpressionParser parser = new ExpressionParser();
        TreeTraversal treeTraversal = new TreeTraversal();
        equationService = new EquationService(repository, parser, treeTraversal);
        
        // Clear repository before each test
        repository.clear();
    }

    @Test
    @DisplayName("Should store equation successfully")
    void testStoreEquation() {
        StoreEquationRequest request = new StoreEquationRequest("3x + 2y - z");
        
        StoreEquationResponse response = equationService.storeEquation(request);
        
        assertNotNull(response);
        assertEquals("Equation stored successfully", response.getMessage());
        assertNotNull(response.getEquationId());
        assertEquals("1", response.getEquationId());
    }

    @Test
    @DisplayName("Should generate sequential IDs for multiple equations")
    void testSequentialIds() {
        StoreEquationRequest request1 = new StoreEquationRequest("x + y");
        StoreEquationRequest request2 = new StoreEquationRequest("a - b");
        
        StoreEquationResponse response1 = equationService.storeEquation(request1);
        StoreEquationResponse response2 = equationService.storeEquation(request2);
        
        assertEquals("1", response1.getEquationId());
        assertEquals("2", response2.getEquationId());
    }

    @Test
    @DisplayName("Should retrieve all stored equations")
    void testGetAllEquations() {
        equationService.storeEquation(new StoreEquationRequest("3x + 2y - z"));
        equationService.storeEquation(new StoreEquationRequest("x^2 + y^2"));
        
        EquationsListResponse response = equationService.getAllEquations();
        
        assertNotNull(response);
        assertEquals(2, response.getEquations().size());
    }

    @Test
    @DisplayName("Should return empty list when no equations stored")
    void testGetAllEquationsEmpty() {
        EquationsListResponse response = equationService.getAllEquations();
        
        assertNotNull(response);
        assertTrue(response.getEquations().isEmpty());
    }

    @Test
    @DisplayName("Should evaluate equation successfully")
    void testEvaluateEquation() {
        StoreEquationResponse storeResponse = equationService.storeEquation(
                new StoreEquationRequest("3x + 2y - z"));
        
        EvaluateEquationRequest evalRequest = new EvaluateEquationRequest(
                Map.of("x", 2.0, "y", 3.0, "z", 1.0));
        
        EvaluateEquationResponse evalResponse = equationService.evaluateEquation(
                storeResponse.getEquationId(), evalRequest);
        
        assertNotNull(evalResponse);
        assertEquals(storeResponse.getEquationId(), evalResponse.getEquationId());
        assertEquals(11.0, evalResponse.getResult(), 0.001);
    }

    @Test
    @DisplayName("Should throw exception for non-existent equation")
    void testEvaluateNonExistentEquation() {
        EvaluateEquationRequest request = new EvaluateEquationRequest(
                Map.of("x", 2.0));
        
        assertThrows(EquationNotFoundException.class, () -> {
            equationService.evaluateEquation("999", request);
        });
    }

    @Test
    @DisplayName("Should evaluate complex equation")
    void testEvaluateComplexEquation() {
        StoreEquationResponse storeResponse = equationService.storeEquation(
                new StoreEquationRequest("x^2 + y^2 - 4"));
        
        EvaluateEquationRequest evalRequest = new EvaluateEquationRequest(
                Map.of("x", 3.0, "y", 4.0));
        
        EvaluateEquationResponse evalResponse = equationService.evaluateEquation(
                storeResponse.getEquationId(), evalRequest);
        
        // 3^2 + 4^2 - 4 = 9 + 16 - 4 = 21
        assertEquals(21.0, evalResponse.getResult(), 0.001);
    }

    @Test
    @DisplayName("Should include variables in evaluation response")
    void testEvaluationResponseContainsVariables() {
        StoreEquationResponse storeResponse = equationService.storeEquation(
                new StoreEquationRequest("x + y"));
        
        Map<String, Double> variables = Map.of("x", 2.0, "y", 3.0);
        EvaluateEquationRequest evalRequest = new EvaluateEquationRequest(variables);
        
        EvaluateEquationResponse evalResponse = equationService.evaluateEquation(
                storeResponse.getEquationId(), evalRequest);
        
        assertEquals(variables, evalResponse.getVariables());
    }

    @Test
    @DisplayName("Should reconstruct infix equation in response")
    void testInfixReconstructionInResponse() {
        StoreEquationResponse storeResponse = equationService.storeEquation(
                new StoreEquationRequest("3x + 2y"));
        
        EvaluateEquationRequest evalRequest = new EvaluateEquationRequest(
                Map.of("x", 1.0, "y", 1.0));
        
        EvaluateEquationResponse evalResponse = equationService.evaluateEquation(
                storeResponse.getEquationId(), evalRequest);
        
        assertNotNull(evalResponse.getEquation());
        assertTrue(evalResponse.getEquation().contains("+"));
    }
}
