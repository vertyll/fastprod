package com.vertyll.fastprod.user.service;

import org.springframework.http.HttpStatus;

import com.vertyll.fastprod.sharedinfrastructure.exception.ErrorCode;

/** The refusals of the users module. */
public enum UserError implements ErrorCode {

    NOT_FOUND(HttpStatus.NOT_FOUND, "errors.user.notFound"),
    EMAIL_TAKEN(HttpStatus.BAD_REQUEST, "errors.user.emailTaken"),
    IDENTITY_UNAVAILABLE(HttpStatus.BAD_GATEWAY, "errors.identity.unavailable");

    private final HttpStatus status;
    private final String key;

    UserError(HttpStatus status, String key) {
        this.status = status;
        this.key = key;
    }

    @Override
    public HttpStatus status() {
        return status;
    }

    @Override
    public String key() {
        return key;
    }
}
