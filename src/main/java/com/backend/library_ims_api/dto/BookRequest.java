package com.backend.library_ims_api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotNull(message = "Kategori wajib dipilih")
        Long categoryId,

        @NotBlank(message = "ISBN wajib diisi")
        @Size(max = 20, message = "ISBN maksimal 20 karakter")
        String isbn,

        @NotBlank(message = "Judul wajib diisi")
        @Size(max = 255, message = "Judul maksimal 255 karakter")
        String title,

        @NotBlank(message = "Penulis wajib diisi")
        @Size(max = 150, message = "Penulis maksimal 150 karakter")
        String author,

        @Size(max = 150, message = "Penerbit maksimal 150 karakter")
        String publisher,

        @Min(value = 1000, message = "Tahun terbit tidak valid")
        @Max(value = 2100, message = "Tahun terbit tidak valid")
        Integer publicationYear,

        @Min(value = 0, message = "Stok tidak boleh negatif")
        Integer stock
) {
}
