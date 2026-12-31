package com.backend.library_ims_api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record LoanRequest(
        @NotNull(message = "Anggota wajib dipilih")
        Long memberId,

        @NotNull(message = "Buku wajib dipilih")
        Long bookId,

        LocalDate loanDate,

        LocalDate dueDate
) {
}
