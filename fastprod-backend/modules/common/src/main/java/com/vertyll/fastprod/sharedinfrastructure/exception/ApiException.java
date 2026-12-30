package com.vertyll.fastprod.sharedinfrastructure.exception;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ApiException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    private final ErrorCode errorCode;
    // A concrete map type keeps the exception serializable; the Map interface is not.
    @SuppressWarnings("PMD.LooseCoupling")
    private final LinkedHashMap<String, Serializable> args;

    public ApiException(ErrorCode errorCode) {
        this(errorCode, Map.of());
    }

    public ApiException(ErrorCode errorCode, Map<String, ? extends Serializable> args) {
        super(errorCode.key());
        this.errorCode = errorCode;
        this.args = new LinkedHashMap<>(args);
    }

    public ApiException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.key(), cause);
        this.errorCode = errorCode;
        this.args = new LinkedHashMap<>();
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public Map<String, Serializable> getArgs() {
        return Collections.unmodifiableMap(args);
    }
}
