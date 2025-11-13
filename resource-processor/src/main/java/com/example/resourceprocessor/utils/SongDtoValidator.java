package com.example.resourceprocessor.utils;

import com.example.resourceprocessor.dto.SongDto;
import com.example.resourceprocessor.exception.ApiException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author jabkevich
 */
@Component
public class SongDtoValidator {

    private final Validator validator;

    public SongDtoValidator(Validator validator) {
        this.validator = validator;
    }

    /**
     * Validates the given SongDto. Throws ApiException if there are violations.
     *
     * @param dto SongDto to validate
     */
    public Map<String, String> getValidateErrors(SongDto dto) {
        Set<ConstraintViolation<SongDto>> violations = validator.validate(dto);

        return violations.stream()
                .collect(Collectors.toMap(
                        v -> v.getPropertyPath().toString(),
                        ConstraintViolation::getMessage
                ));
    }

}

