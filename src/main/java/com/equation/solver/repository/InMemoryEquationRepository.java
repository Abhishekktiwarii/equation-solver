package com.equation.solver.repository;

import com.equation.solver.model.Equation;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory repository for storing equations.
 * Uses ConcurrentHashMap for thread-safe operations.
 */
@Repository
public class InMemoryEquationRepository {

    private final Map<String, Equation> equations = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Save an equation and generate a unique ID.
     *
     * @param equation the equation to save
     * @return the saved equation with generated ID
     */
    public Equation save(Equation equation) {
        if (equation.getEquationId() == null) {
            equation.setEquationId(String.valueOf(idGenerator.getAndIncrement()));
        }
        equations.put(equation.getEquationId(), equation);
        return equation;
    }

    /**
     * Find an equation by ID.
     *
     * @param equationId the equation ID
     * @return Optional containing the equation if found
     */
    public Optional<Equation> findById(String equationId) {
        return Optional.ofNullable(equations.get(equationId));
    }

    /**
     * Find all stored equations.
     *
     * @return list of all equations
     */
    public List<Equation> findAll() {
        return new ArrayList<>(equations.values());
    }

    /**
     * Delete an equation by ID.
     *
     * @param equationId the equation ID
     */
    public void deleteById(String equationId) {
        equations.remove(equationId);
    }

    /**
     * Clear all equations (useful for testing).
     */
    public void clear() {
        equations.clear();
        idGenerator.set(1);
    }

    /**
     * Get the count of stored equations.
     *
     * @return number of equations
     */
    public int count() {
        return equations.size();
    }
}
