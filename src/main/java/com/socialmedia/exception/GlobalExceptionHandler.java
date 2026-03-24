package com.socialmedia.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles Like module exceptions and returns clean JSON responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles duplicate like errors.
     *
     * @param ex thrown exception
     * @return JSON error response
     */
    @ExceptionHandler(LikeAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleAlreadyExists(LikeAlreadyExistsException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * Handles like-not-found errors.
     *
     * @param ex thrown exception
     * @return JSON error response
     */
    @ExceptionHandler(LikeNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(LikeNotFoundException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Handles unexpected errors.
     *
     * @param ex thrown exception
     * @return JSON error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneral(Exception ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Something went wrong: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
