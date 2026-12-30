package com.vertyll.fastprod.employee.service;

import org.springframework.http.HttpStatus;

import com.vertyll.fastprod.sharedinfrastructure.exception.ErrorCode;

/** The refusals of the employees module. */
public enum EmployeeError implements ErrorCode {

    NOT_FOUND(HttpStatus.NOT_FOUND, "errors.employee.notFound"),
    INACTIVE(HttpStatus.BAD_REQUEST, "errors.employee.inactive"),
    ALREADY_DELETED(HttpStatus.BAD_REQUEST, "errors.employee.alreadyDeleted");

    private final HttpStatus status;
    private final String key;

    EmployeeError(HttpStatus status, String key) {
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
