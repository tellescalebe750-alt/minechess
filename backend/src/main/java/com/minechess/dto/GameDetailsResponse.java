package com.minechess.dto;

public record GameDetailsResponse(
        Long matchId,
        String shareCode,
        String status,
        String fen,
        UserDto whitePlayer,
        UserDto blackPlayer
) {
}
