package com.saicodes.chat_server.utils;

import com.saicodes.chat_server.dto.response.ErrorResponse;
import com.saicodes.chat_server.dto.response.SuccessResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class Responses {
    public <T> ResponseEntity<SuccessResponse<T>> buildSuccessResponse(
            HttpStatus status, String message, T data) {
        return ResponseEntity
                .status(status)
                .body(
                        SuccessResponse.of(message, data)
                );
    }

    public <T> ResponseEntity<ErrorResponse<T>> buildErrorResponse(HttpStatus status, String message, T errors) {
        return ResponseEntity
                .status(status)
                .body(
                        ErrorResponse.of(message, errors)
                );
    }
}
