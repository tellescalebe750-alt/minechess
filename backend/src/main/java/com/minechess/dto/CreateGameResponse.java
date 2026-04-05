package com.minechess.dto;

public record CreateGameResponse(
        Long matchId,
        String shareCode
) {
}
