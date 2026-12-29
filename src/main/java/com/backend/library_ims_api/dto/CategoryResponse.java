package com.backend.library_ims_api.dto;

public record CategoryResponse(
        Long categoryId,
        String categoryName,
        String description
) {
}
