package com.saicodes.chat_server.dto.command;

import com.saicodes.chat_server.enums.Role;
import lombok.Builder;

@Builder
public record AuthUserCommand(
        String email,
        String password,
        String username,
        String role,
        String userAgent,
        String ipAddress
){
}
