package com.vertyll.fastprod.sharedinfrastructure.exception;

import java.io.Serializable;

import org.springframework.http.HttpStatus;

/**
 * A kind of refusal. Each module lists its own in an enum that implements this, so one exception and one handler serve
 * them all.
 */
public interface ErrorCode extends Serializable {

    HttpStatus status();

    /** The code of the problem document, the key of its text in the translations. */
    String key();

    /** Whether it says no more than its status; each of the others is described in {@code docs/problems.md}. */
    default boolean ofStatus() {
        return false;
    }
}
