package com.equation.solver.service;

import com.equation.solver.dto.*;
import com.equation.solver.exception.EquationNotFoundException;
import com.equation.solver.model.Equation;
import com.equation.solver.model.TreeNode;
import com.equation.solver.repository.InMemoryEquationRepository;
import com.equation.solver.util.ExpressionParser;
import com.equation.solver.util.TreeTraversal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service layer for managing algebraic equations.
 * Implements business logic for storing, retrieving, and evaluating equations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EquationService {

    private final InMemoryEquationRepository repository;
    private final ExpressionParser expressionParser;
    private final TreeTraversal treeTraversal;

    /**
     * Store a new algebraic equation.
     *
     * @param request the store equation request
     * @return response containing equation ID and success message
     */
    public StoreEquationResponse storeEquation(StoreEquationRequest request) {
        log.info("Storing equation: {}", request.getEquation());

        // Parse equation into postfix tree
        TreeNode postfixTree = expressionParser.parseToTree(request.getEquation());

        // Create and save equation
        Equation equation = new Equation();
        equation.setOriginalEquation(request.getEquation());
        equation.setPostfixTree(postfixTree);

        Equation savedEquation = repository.save(equation);

        log.info("Equation stored successfully with ID: {}", savedEquation.getEquationId());

        return new StoreEquationResponse(
                "Equation stored successfully",
                savedEquation.getEquationId()
        );
    }

    /**
     * Retrieve all stored equations.
     *
     * @return response containing list of all equations
     */
    public EquationsListResponse getAllEquations() {
        log.info("Retrieving all equations");

        List<Equation> equations = repository.findAll();

        List<EquationInfo> equationInfos = equations.stream()
                .map(eq -> new EquationInfo(
                        eq.getEquationId(),
                        treeTraversal.toInfix(eq.getPostfixTree())
                ))
                .collect(Collectors.toList());

        log.info("Retrieved {} equations", equationInfos.size());

        return new EquationsListResponse(equationInfos);
    }

    /**
     * Evaluate a specific equation with provided variable values.
     *
     * @param equationId the equation ID
     * @param request    the evaluation request with variable values
     * @return response containing the evaluation result
     */
    public EvaluateEquationResponse evaluateEquation(String equationId, EvaluateEquationRequest request) {
        log.info("Evaluating equation ID: {} with variables: {}", equationId, request.getVariables());

        // Find the equation
        Equation equation = repository.findById(equationId)
                .orElseThrow(() -> new EquationNotFoundException(
                        "Equation not found with ID: " + equationId));

        // Evaluate the expression tree
        Map<String, Double> variables = request.getVariables();
        double result = treeTraversal.evaluate(equation.getPostfixTree(), variables);

        // Reconstruct the infix equation for response
        String infixEquation = treeTraversal.toInfix(equation.getPostfixTree());

        log.info("Equation evaluated successfully. Result: {}", result);

        return new EvaluateEquationResponse(
                equationId,
                infixEquation,
                variables,
                result
        );
    }
}
