package com.vertyll.fastprod.file.storage;

import org.springframework.http.HttpStatus;

import com.vertyll.fastprod.sharedinfrastructure.exception.ErrorCode;

/** The refusals of a picture. */
public enum PictureError implements ErrorCode {

    REQUIRED(HttpStatus.BAD_REQUEST, "errors.picture.required"),
    UNSUPPORTED(HttpStatus.BAD_REQUEST, "errors.picture.unsupported"),
    CROP_INVALID(HttpStatus.BAD_REQUEST, "errors.picture.cropInvalid");

    private final HttpStatus status;
    private final String key;

    PictureError(HttpStatus status, String key) {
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
