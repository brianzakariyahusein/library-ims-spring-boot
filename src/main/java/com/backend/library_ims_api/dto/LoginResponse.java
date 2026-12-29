package com.backend.library_ims_api.dto;

public record LoginResponse(
        String token,
        String tokenType
) {
}
