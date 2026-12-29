package com.backend.library_ims_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LibrarianCreateRequest(
        @NotBlank(message = "Nama librarian wajib diisi")
        @Size(max = 150, message = "Nama librarian maksimal 150 karakter")
        String librarianName,

        @NotBlank(message = "Email wajib diisi")
        @Email(message = "Format email tidak valid")
        @Size(max = 150, message = "Email maksimal 150 karakter")
        String email,

        @NotBlank(message = "Password wajib diisi")
        @Size(min = 8, max = 100, message = "Password harus 8-100 karakter")
        String password
) {
}
