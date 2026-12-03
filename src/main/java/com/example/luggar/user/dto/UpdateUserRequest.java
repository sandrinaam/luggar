package com.example.luggar.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(

        @NotBlank(message = "First name is required.")
        @Size(max = 50)
        String firstName,

        @NotBlank(message = "Last name is required.")
        @Size(max = 50)
        String lastName,

        @NotBlank(message = "Email is required.")
        @Email(message = "Email is not valid.")
        @Size(max = 100)
        String email,

        @Size(min = 8, message = "Password must be at least 8 characters.")
        String password
) {
}
