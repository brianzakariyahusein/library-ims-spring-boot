package com.backend.library_ims_api.dto;

import com.backend.library_ims_api.entity.LoanStatus;

import java.time.LocalDate;

public record LoanResponse(
        Long loanId,
        Long memberId,
        String memberName,
        Long bookId,
        String bookTitle,
        Long librarianId,
        String librarianName,
        LocalDate loanDate,
        LocalDate dueDate,
        LoanStatus status
) {
}
