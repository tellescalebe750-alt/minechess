package com.minechess.dto;

public record AuthResponse(
        String token,
        UserDto user
) {
}
