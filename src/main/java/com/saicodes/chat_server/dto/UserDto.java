package com.saicodes.chat_server.dto;

public record UserDto(
        Long id,
        String username,
        String email
) {
}
