package com.saicodes.chat_server.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SuccessResponse<T>(

        boolean success,
        String message,
        T data,
        LocalDateTime timestamp

) {
    // simple factory method to create success response
    public  static <T> SuccessResponse<T> of(String message, T data){
        return new SuccessResponse<>(
                true,
                message,
                data,
                LocalDateTime.now()
        );
    }
}
