package com.example.resourceprocessor.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * @author jabkevich
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String errorMessage,
        Map<String, String> details,
        String errorCode
) {}