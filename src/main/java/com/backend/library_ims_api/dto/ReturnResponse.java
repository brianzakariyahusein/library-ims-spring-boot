package com.backend.library_ims_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReturnResponse(
        Long returnId,
        Long loanId,
        Long memberId,
        String memberName,
        Long bookId,
        String bookTitle,
        LocalDate returnDate,
        String bookCondition,
        BigDecimal fine
) {
}
