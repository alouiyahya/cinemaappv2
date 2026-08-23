package com.aflami.exception;

/**
 * Levee quand une entite demandee (par id) n'existe pas.
 * Traduite en 404 par ApiExceptionHandler (JSON) ou AdminExceptionHandler (page HTML).
 */
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
