package com.vertyll.fastprod.sharedinfrastructure.exception;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.google.common.base.CaseFormat;

import lombok.extern.slf4j.Slf4j;

import static java.util.Objects.requireNonNullElse;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    public static final String ERRORS_PROPERTY = "errors";

    private static final String INVALID_VALUE = "validation.invalid";
    private static final String VALIDATION_FAILED = "errors.common.validationFailed";
    private static final String INVALID_CREDENTIALS = "errors.auth.invalidCredentials";
    private static final String ACCOUNT_IS_DISABLED = "errors.auth.accountDisabled";
    private static final String ACCOUNT_IS_LOCKED = "errors.auth.accountLocked";

    @ExceptionHandler(ApiException.class)
    public ProblemDetail handleApiException(ApiException ex) {
        if (ex.getStatus().is5xxServerError()) {
            // The person is told only that it failed, so what did is kept here.
            log.error("Request failed: {}", ex.getMessage(), ex);
        }
        return Problems.of(ex.getStatus(), requireNonNullElse(ex.getMessage(), Problems.UNEXPECTED), ex.getArgs());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, List<String>> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String message = requireNonNullElse(error.getDefaultMessage(), INVALID_VALUE);
            errors
                .computeIfAbsent(
                    CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, error.getField()),
                    _ -> new ArrayList<>()
                )
                .add(message);
        });

        ProblemDetail problem = Problems.of(HttpStatus.BAD_REQUEST, VALIDATION_FAILED);
        problem.setProperty(ERRORS_PROPERTY, errors);
        return problem;
    }

    @ExceptionHandler(
        {
            HttpMessageNotReadableException.class,
            TypeMismatchException.class
        }
    )
    public ProblemDetail handleUnreadableRequest(Exception ignoredEx) {
        return Problems.of(HttpStatus.BAD_REQUEST, INVALID_VALUE);
    }

    /** A path whose identifier is no identifier leads to nothing, as one of an entry that does not exist. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ex.getParameter().hasParameterAnnotation(PathVariable.class)
                ? Problems.of(HttpStatus.NOT_FOUND, Problems.NOT_FOUND) : handleUnreadableRequest(ex);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail handleNoResource(NoResourceFoundException ignoredEx) {
        return Problems.of(HttpStatus.NOT_FOUND, Problems.NOT_FOUND);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleTooLargeUpload(MaxUploadSizeExceededException ignoredEx) {
        return Problems.of(HttpStatus.CONTENT_TOO_LARGE, Problems.FILE_TOO_LARGE);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentialsException(BadCredentialsException ignoredEx) {
        return Problems.of(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS);
    }

    @ExceptionHandler(DisabledException.class)
    public ProblemDetail handleDisabledException(DisabledException ignoredEx) {
        return Problems.of(HttpStatus.FORBIDDEN, ACCOUNT_IS_DISABLED);
    }

    @ExceptionHandler(LockedException.class)
    public ProblemDetail handleLockedException(LockedException ignoredEx) {
        return Problems.of(HttpStatus.FORBIDDEN, ACCOUNT_IS_LOCKED);
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ProblemDetail handleAuthorizationDeniedException(AuthorizationDeniedException ignoredEx) {
        return Problems.of(HttpStatus.FORBIDDEN, Problems.FORBIDDEN);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDeniedException(AccessDeniedException ignoredEx) {
        return Problems.of(HttpStatus.FORBIDDEN, Problems.ACCESS_DENIED);
    }

    @ExceptionHandler(AuthenticationCredentialsNotFoundException.class)
    public ProblemDetail handleAuthenticationCredentialsNotFoundException(
        AuthenticationCredentialsNotFoundException ignoredEx
    ) {
        return Problems.of(HttpStatus.UNAUTHORIZED, Problems.AUTHENTICATION_REQUIRED);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleException(Exception ex) {
        log.error("Unhandled exception", ex);
        return Problems.of(HttpStatus.INTERNAL_SERVER_ERROR, Problems.UNEXPECTED);
    }
}
