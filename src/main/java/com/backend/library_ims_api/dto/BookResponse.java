package com.backend.library_ims_api.dto;

public record BookResponse(
        Long bookId,
        Long categoryId,
        String categoryName,
        String isbn,
        String title,
        String author,
        String publisher,
        Integer publicationYear,
        Integer stock
) {
}
