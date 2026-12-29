package com.backend.library_ims_api.dto;

import java.time.LocalDate;

public record MemberResponse(
        Long memberId,
        String memberName,
        String email,
        String phone,
        String address,
        LocalDate registrationDate
) {
}
