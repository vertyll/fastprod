package com.vertyll.fastprod.translation;

import org.springframework.http.HttpStatus;

import com.vertyll.fastprod.sharedinfrastructure.exception.ErrorCode;

/** The refusals of the translations module. */
public enum TranslationError implements ErrorCode {

    NOT_FOUND(HttpStatus.NOT_FOUND, "errors.translation.notFound"),
    LOCKED(HttpStatus.CONFLICT, "errors.translation.locked"),
    LANGUAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "errors.translation.languageNotFound"),
    EMPTY_MESSAGE(HttpStatus.BAD_REQUEST, "errors.translation.emptyMessage"),
    INVALID_MESSAGE(HttpStatus.BAD_REQUEST, "errors.translation.invalidMessage"),
    PLURAL_FORMS(HttpStatus.BAD_REQUEST, "errors.translation.pluralForms"),
    UNKNOWN_PLACEHOLDERS(HttpStatus.BAD_REQUEST, "errors.translation.unknownPlaceholders"),
    IMPORT_REJECTED(HttpStatus.BAD_REQUEST, "errors.translation.import.rejected"),
    IMPORT_INVALID_FILE(HttpStatus.BAD_REQUEST, "errors.translation.import.invalidFile"),
    IMPORT_INVALID_HEADER(HttpStatus.BAD_REQUEST, "errors.translation.import.invalidHeader");

    private final HttpStatus status;
    private final String key;

    TranslationError(HttpStatus status, String key) {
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
