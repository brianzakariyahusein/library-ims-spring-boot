package com.backend.library_ims_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Email wajib diisi")
        @Email(message = "Format email tidak valid")
        @Size(max = 150, message = "Email maksimal 150 karakter")
        String email,

        @NotBlank(message = "Password wajib diisi")
        String password
) {
}
