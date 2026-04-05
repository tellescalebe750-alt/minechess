package com.minechess.dto;

import java.time.OffsetDateTime;

public record MatchHistoryDto(
        Long matchId,
        String opponentName,
        String opponentAvatarUrl,
        String result,
        String playedAs,
        OffsetDateTime playedAt,
        String pgn
) {
}
