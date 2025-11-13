package com.example.resource.validators;

import com.example.resource.validators.constrains.CsvIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * @author jabkevich
 */
@Documented
@Constraint(validatedBy = CsvIdValidator.class)
@Target({ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCsvIdList {
    String message() default "Invalid CSV format for IDs";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}