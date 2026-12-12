package com.mycompany.smarthospitalmanagmentsystem.validation;

public class Validator {

    private Validator() {
    }

    public static String requiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty."
            );
        }
        return value.trim();
    }
}
