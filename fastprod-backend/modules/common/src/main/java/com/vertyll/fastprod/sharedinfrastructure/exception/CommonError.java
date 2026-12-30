package com.vertyll.fastprod.sharedinfrastructure.exception;

import org.springframework.http.HttpStatus;

/** The refusals that belong to no one module. */
public enum CommonError implements ErrorCode {

    UNEXPECTED(HttpStatus.INTERNAL_SERVER_ERROR, "errors.common.unexpected", true),
    NOT_FOUND(HttpStatus.NOT_FOUND, "errors.common.notFound", true),
    FILE_TOO_LARGE(HttpStatus.CONTENT_TOO_LARGE, "errors.common.fileTooLarge", true),
    FORBIDDEN(HttpStatus.FORBIDDEN, "errors.auth.forbidden", true),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "errors.auth.accessDenied", true),
    AUTHENTICATION_REQUIRED(HttpStatus.UNAUTHORIZED, "errors.auth.authenticationRequired", true),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "errors.auth.invalidCredentials"),
    ACCOUNT_DISABLED(HttpStatus.FORBIDDEN, "errors.auth.accountDisabled"),
    ACCOUNT_LOCKED(HttpStatus.FORBIDDEN, "errors.auth.accountLocked"),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "errors.common.validationFailed"),
    INVALID_VALUE(HttpStatus.BAD_REQUEST, "validation.invalid");

    private final HttpStatus status;
    private final String key;
    private final boolean ofStatus;

    CommonError(HttpStatus status, String key) {
        this(status, key, false);
    }

    CommonError(HttpStatus status, String key, boolean ofStatus) {
        this.status = status;
        this.key = key;
        this.ofStatus = ofStatus;
    }

    @Override
    public HttpStatus status() {
        return status;
    }

    @Override
    public String key() {
        return key;
    }

    @Override
    public boolean ofStatus() {
        return ofStatus;
    }
}
