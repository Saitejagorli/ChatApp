package com.saicodes.chat_server.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = {RoleValidator.class})
@Target({ElementType.FIELD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidRole {

    String message() default "Invalid role provided";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
