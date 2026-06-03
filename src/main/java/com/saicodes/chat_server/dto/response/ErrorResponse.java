package com.saicodes.chat_server.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse<T>(
        boolean success,
        String message,
        T errors,
        LocalDateTime timestamp
) {
    // simple factory method to create error response
    public static <T> ErrorResponse<T> of(String message, T errors) {
        return new ErrorResponse<>(
                false,
                message,
                errors,
                LocalDateTime.now()
        );
    }
}
