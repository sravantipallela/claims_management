package com.sravantipallela.claims.exception;

/** No claim with the given id. Mapped to 404 Not Found. */
public class ClaimNotFoundException extends RuntimeException {

    public ClaimNotFoundException(Long id) {
        super("Claim " + id + " not found");
    }
}
