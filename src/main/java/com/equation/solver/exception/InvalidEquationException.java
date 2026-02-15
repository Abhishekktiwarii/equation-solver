package com.equation.solver.exception;

/**
 * Exception thrown when an equation has invalid syntax.
 */
public class InvalidEquationException extends RuntimeException {
    public InvalidEquationException(String message) {
        super(message);
    }

    public InvalidEquationException(String message, Throwable cause) {
        super(message, cause);
    }
}
