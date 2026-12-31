package com.backend.library_ims_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ReturnRequest(
        @NotNull(message = "Peminjaman wajib dipilih")
        Long loanId,

        LocalDate returnDate,

        @NotBlank(message = "Kondisi buku wajib diisi")
        @Size(max = 50, message = "Kondisi buku maksimal 50 karakter")
        String bookCondition
) {
}
