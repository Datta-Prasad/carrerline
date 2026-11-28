package com.klef.ms.sdp.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void handleResponseStatusExceptionPreservesStatusAndReason() {
        ResponseStatusException exception = new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "A valid bearer token is required to access the Job service");

        ResponseEntity<java.util.Map<String, Object>> response =
                exceptionHandler.handleResponseStatusException(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(401, response.getBody().get("status"));
        assertEquals(
                "A valid bearer token is required to access the Job service",
                response.getBody().get("message"));
    }
}
