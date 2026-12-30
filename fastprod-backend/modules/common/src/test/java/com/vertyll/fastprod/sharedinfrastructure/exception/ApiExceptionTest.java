package com.vertyll.fastprod.sharedinfrastructure.exception;

import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionTest {

    @Test
    void itSaysWhyByTheKeyOfTheCode() {
        ApiException exception = new ApiException(CommonError.INVALID_VALUE, Map.of("max", 3));

        assertEquals(CommonError.INVALID_VALUE, exception.getErrorCode());
        assertEquals("validation.invalid", exception.getMessage());
        assertEquals(Map.of("max", 3), exception.getArgs());
    }
}
