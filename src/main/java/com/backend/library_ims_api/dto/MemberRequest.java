package com.backend.library_ims_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record MemberRequest(
        @NotBlank(message = "Nama anggota wajib diisi")
        @Size(max = 150, message = "Nama anggota maksimal 150 karakter")
        String memberName,

        @NotBlank(message = "Email wajib diisi")
        @Email(message = "Format email tidak valid")
        @Size(max = 150, message = "Email maksimal 150 karakter")
        String email,

        @Size(max = 20, message = "Nomor telepon maksimal 20 karakter")
        String phone,

        String address,

        LocalDate registrationDate
) {
}
