package com.saicodes.chat_server.dto.request;

import com.saicodes.chat_server.validation.ValidRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 254, message = "Email address cannot exceed 254 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters long")
        @Size(max = 128, message = "Password cannot exceed 128 characters")
        String password,

        @NotBlank(message = "Role is required")
        @ValidRole
        String role

)
{

}
