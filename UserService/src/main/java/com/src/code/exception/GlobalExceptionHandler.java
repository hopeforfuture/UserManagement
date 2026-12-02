
package com.src.code.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import com.src.code.exception.user.InvalidCityException;
import com.src.code.exception.user.InvalidImageException;
import com.src.code.exception.user.InvalidStateException;
import com.src.code.exception.user.UserNotFoundException;
import com.src.code.exception.user.UserAlreadyExistsException;
import com.src.code.exception.user.UserOperationException;
import com.src.code.exception.user.LocationServiceUnavailableException;
import com.src.code.exception.user.LocationServiceIntegrationException;

import com.src.code.exception.occupation.OccupationNotFoundException;
import com.src.code.exception.occupation.OccupationAlreadyExistsException;
import com.src.code.exception.occupation.OccupationOperationException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ================= USER EXCEPTIONS =================

    // User Not Found
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(
            UserNotFoundException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }


    // User Already Exists
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleUserAlreadyExists(
            UserAlreadyExistsException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }


    // User Operation Exception
    @ExceptionHandler(UserOperationException.class)
    public ResponseEntity<Map<String, Object>> handleUserOperation(
            UserOperationException ex) {

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage()
        );
    }


    // ================= OCCUPATION EXCEPTIONS =================

    // Occupation Not Found
    @ExceptionHandler(OccupationNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleOccupationNotFound(
            OccupationNotFoundException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }


    // Occupation Already Exists
    @ExceptionHandler(OccupationAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleOccupationAlreadyExists(
            OccupationAlreadyExistsException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }


    // Occupation Operation Exception
    @ExceptionHandler(OccupationOperationException.class)
    public ResponseEntity<Map<String, Object>> handleOccupationOperation(
            OccupationOperationException ex) {

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage()
        );
    }


    // ================= CITY / STATE EXCEPTIONS =================

    // Invalid or Inactive City / City-State Mismatch
    @ExceptionHandler(InvalidCityException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCity(
            InvalidCityException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }


    // Invalid or Inactive State
    @ExceptionHandler(InvalidStateException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidState(
            InvalidStateException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }


    // ================= IMAGE EXCEPTIONS =================

    // Invalid Image
    @ExceptionHandler(InvalidImageException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidImage(
            InvalidImageException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }


    // ================= FEIGN CLIENT EXCEPTIONS =================

    // Location Service Unavailable
    @ExceptionHandler(LocationServiceUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleLocationServiceUnavailable(
            LocationServiceUnavailableException ex) {

        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                ex.getMessage()
        );
    }


    // Unexpected Location Service Response
    @ExceptionHandler(LocationServiceIntegrationException.class)
    public ResponseEntity<Map<String, Object>> handleLocationServiceIntegration(
            LocationServiceIntegrationException ex) {

        return buildResponse(
                HttpStatus.BAD_GATEWAY,
                ex.getMessage()
        );
    }


    // ================= VALIDATION EXCEPTIONS =================

    // Bean Validation Errors (@NotBlank, @Email, @Size, etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage(),
                        (first, second) -> first
                ));

        Map<String, Object> response = Map.of(
                "timestamp", LocalDateTime.now(),
                "status", HttpStatus.BAD_REQUEST.value(),
                "error", HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "message", "Validation failed",
                "details", errors
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }


    // Invalid JSON / Enum / DOB Format
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidRequestBody(
            HttpMessageNotReadableException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid request data. Please check JSON, gender and date format (yyyy-MM-dd)."
        );
    }


    // ================= FILE UPLOAD EXCEPTIONS =================

    // Maximum Upload Size Exceeded
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxUploadSize(
            MaxUploadSizeExceededException ex) {

        return buildResponse(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "Uploaded file exceeds the maximum allowed size"
        );
    }


    // ================= DATABASE EXCEPTIONS =================

    // Unique Constraint / Database Integrity Violation
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDatabaseConstraint(
            DataIntegrityViolationException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "A record with the supplied unique information already exists"
        );
    }


    // ================= COMMON EXCEPTION =================

    // Unexpected Exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {

        // Log complete exception and stack trace
        log.error("Unexpected error occurred: ", ex);

        // Extract actual exception message
        String errorMessage = ex.getMessage();

        if (errorMessage == null || errorMessage.isBlank()) {
            errorMessage = "An unexpected error occurred";
        }

        Map<String, Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.put("error", HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        response.put("message", errorMessage);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }


    // ================= COMMON RESPONSE BUILDER =================

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String message) {

        Map<String, Object> response = Map.of(
                "timestamp", LocalDateTime.now(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}
