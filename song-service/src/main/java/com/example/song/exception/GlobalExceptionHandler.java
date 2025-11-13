package com.example.song.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author jabkevich
 */


@RestControllerAdvice
public class GlobalExceptionHandler {


    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApi(ApiException ex) {
        log.error(ex.getMessage(), ex);
        ErrorResponse err = new ErrorResponse(
                ex.getMessage(),
                ex.getDetails(),
                String.valueOf(ex.getErrorCode().value())
        );
        return ResponseEntity
                .status(ex.getErrorCode())
                .body(err);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        log.error(ex.getMessage(), ex);
        var details = ex.getFieldErrors().stream()
                .collect(Collectors.toMap(
                        err -> err.getField(),
                        err -> err.getDefaultMessage()
                ));
        ErrorResponse err = new ErrorResponse(
                "Validation error",
                details,
                String.valueOf(HttpStatus.BAD_REQUEST.value())
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(err);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraint(ConstraintViolationException ex) {
        var violation = ex.getConstraintViolations().iterator().next();
        String path = violation.getPropertyPath().toString();
        String raw  = String.valueOf(violation.getInvalidValue());
        String msg;

        if (violation.getMessage().contains("comma-separated")) {
            String badToken = Stream.of(raw.split(","))
                    .filter(token -> !token.matches("\\d+"))
                    .findFirst()
                    .orElse(raw);
            msg = "Invalid ID format: '" + badToken + "'. Only positive integers are allowed";
        } else {
            msg = "Invalid value '" + raw + "' for ID. Must be a positive integer";
        }

        ErrorResponse err = new ErrorResponse(msg, null, "400");
        return ResponseEntity.badRequest().body(err);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
        String actual = ex.getContentType() != null
                ? ex.getContentType().toString()
                : "none";
        String msg = "Invalid file format: " + actual + ". Only MP3 files are allowed";
        ErrorResponse err = new ErrorResponse(msg, null, "400");
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(err);
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String param = ex.getName();
        String invalidValue = ex.getValue() != null ? ex.getValue().toString() : "null";


        ErrorResponse err = new ErrorResponse(
                String.format("Invalid value '%s' for ID. Must be a positive integer", invalidValue),
                null,
                String.valueOf(HttpStatus.BAD_REQUEST.value())
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(err);
    }

//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ErrorResponse> handleAll(Exception ex) {
//        log.error(ex.getMessage(), ex);
//        ErrorResponse err = new ErrorResponse(
//                "Internal server error",
//                null,
//                String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value())
//        );
//        return ResponseEntity
//                .status(HttpStatus.INTERNAL_SERVER_ERROR)
//                .body(err);
//    }
}
