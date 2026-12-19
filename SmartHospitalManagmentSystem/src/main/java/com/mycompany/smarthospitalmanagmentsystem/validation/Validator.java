package com.mycompany.smarthospitalmanagmentsystem.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Validator {

    private Validator() {
    }

    public static String requiredText(String value, String fieldName) {

        Objects.requireNonNull(value, fieldName + " cannot be null");

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty."
            );
        }
        return value.trim();
    }

    public static List<String> validatedTextList(
        List<String> values, String fieldName) {

    Objects.requireNonNull(values, fieldName + " cannot be null.");

    List<String> validatedValues = new ArrayList<>();

    for (String value : values) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot contain null or blank values.");
        }

        validatedValues.add(value.trim());
    }

    return List.copyOf(validatedValues);
}
}
