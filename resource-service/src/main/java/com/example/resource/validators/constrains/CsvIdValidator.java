package com.example.resource.validators.constrains;

import com.example.resource.validators.ValidCsvIdList;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * @author jabkevich
 */
public class CsvIdValidator implements ConstraintValidator<ValidCsvIdList, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) return false;
        if (value.length() > 200) return false;

        try {
            for (String s : value.split(",")) {
                long l = Long.parseLong(s.trim());
                if (l <= 0) return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
