package com.saicodes.chat_server.validation;

import com.saicodes.chat_server.enums.Role;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;

public class RoleValidator implements ConstraintValidator<ValidRole, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {

        //let @NotBlank handle empty values!
        if(value == null || value.trim().isEmpty()){
            return true;
        }

        // check if string matches one of our enum values ignoring case
        return Arrays.stream(Role.values())
                .anyMatch(role -> role.name().equalsIgnoreCase(value.toUpperCase()));
    }
}
