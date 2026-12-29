package com.backend.library_ims_api.dto;

public record LibrarianResponse(
        Long librarianId,
        String librarianName,
        String email
) {
}
