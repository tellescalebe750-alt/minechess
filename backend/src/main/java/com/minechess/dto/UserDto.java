package com.minechess.dto;

public record UserDto(
        Long id,
        String name,
        String email,
        String avatarUrl
) {
}
