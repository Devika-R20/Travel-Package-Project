package com.example.travel.exception;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<Map<String, String>> json(int status, String message) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("error", message == null ? "Error" : message));
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, String>> handleApi(ApiException ex) {
        return json(ex.getStatus(), ex.getMessage());
    }

    // Unknown routes (404), wrong method (405), bad media type, etc.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleAny(Exception ex) {
        if (ex instanceof ErrorResponse er) {
            int status = er.getStatusCode().value();
            return json(status, status == 404 ? "Not found" : "Request error");
        }
        return json(500, "Internal server error");
    }
}
