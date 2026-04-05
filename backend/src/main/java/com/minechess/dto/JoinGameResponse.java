package com.minechess.dto;

public record JoinGameResponse(
        Long matchId,
        String shareCode,
        UserDto whitePlayer,
        UserDto blackPlayer
) {
}
