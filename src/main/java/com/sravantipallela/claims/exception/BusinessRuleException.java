package com.sravantipallela.claims.exception;

/**
 * The request is valid on its own but conflicts with the claim's current state,
 * e.g. editing a settled claim or an invalid status transition. Mapped to 409 Conflict.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
