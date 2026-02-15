package com.equation.solver.controller;

import com.equation.solver.dto.*;
import com.equation.solver.service.EquationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for EquationController.
 */
@WebMvcTest(EquationController.class)
class EquationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EquationService equationService;

    @BeforeEach
    void setUp() {
        // Setup can be added if needed
    }

    @Test
    @DisplayName("POST /api/equations/store should return 201 Created")
    void testStoreEquation() throws Exception {
        StoreEquationRequest request = new StoreEquationRequest("3x + 2y - z");
        StoreEquationResponse response = new StoreEquationResponse(
                "Equation stored successfully", "1");

        when(equationService.storeEquation(any(StoreEquationRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/equations/store")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Equation stored successfully"))
                .andExpect(jsonPath("$.equationId").value("1"));
    }

    @Test
    @DisplayName("POST /api/equations/store should return 400 for blank equation")
    void testStoreEquationBlank() throws Exception {
        StoreEquationRequest request = new StoreEquationRequest("");

        mockMvc.perform(post("/api/equations/store")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/equations should return 200 OK with equations list")
    void testGetAllEquations() throws Exception {
        List<EquationInfo> equations = List.of(
                new EquationInfo("1", "3 * x + 2 * y - z"),
                new EquationInfo("2", "x ^ 2 + y ^ 2 - 4")
        );
        EquationsListResponse response = new EquationsListResponse(equations);

        when(equationService.getAllEquations()).thenReturn(response);

        mockMvc.perform(get("/api/equations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equations").isArray())
                .andExpect(jsonPath("$.equations.length()").value(2))
                .andExpect(jsonPath("$.equations[0].equationId").value("1"))
                .andExpect(jsonPath("$.equations[1].equationId").value("2"));
    }

    @Test
    @DisplayName("POST /api/equations/{id}/evaluate should return 200 OK with result")
    void testEvaluateEquation() throws Exception {
        String equationId = "1";
        EvaluateEquationRequest request = new EvaluateEquationRequest(
                Map.of("x", 2.0, "y", 3.0, "z", 1.0));
        EvaluateEquationResponse response = new EvaluateEquationResponse(
                "1",
                "3 * x + 2 * y - z",
                Map.of("x", 2.0, "y", 3.0, "z", 1.0),
                11.0
        );

        when(equationService.evaluateEquation(eq(equationId), any(EvaluateEquationRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/equations/{equationId}/evaluate", equationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equationId").value("1"))
                .andExpect(jsonPath("$.result").value(11.0))
                .andExpect(jsonPath("$.variables.x").value(2.0))
                .andExpect(jsonPath("$.variables.y").value(3.0))
                .andExpect(jsonPath("$.variables.z").value(1.0));
    }

    @Test
    @DisplayName("POST /api/equations/{id}/evaluate should return 400 for null variables")
    void testEvaluateEquationNullVariables() throws Exception {
        String equationId = "1";
        String requestJson = "{\"variables\": null}";

        mockMvc.perform(post("/api/equations/{equationId}/evaluate", equationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle Content-Type application/json")
    void testContentTypeJson() throws Exception {
        StoreEquationRequest request = new StoreEquationRequest("x + y");
        StoreEquationResponse response = new StoreEquationResponse(
                "Equation stored successfully", "1");

        when(equationService.storeEquation(any(StoreEquationRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/equations/store")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}
