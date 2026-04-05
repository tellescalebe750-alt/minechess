package com.minechess.dto;

public record GameEvent(
        GameEventType type,
        Long playerId,
        String from,
        String to,
        String promotion,
        String san,
        String fen,
        String pgn,
        String result,
        String message
) {

    public static GameEvent move(Long playerId, String from, String to, String promotion, String san, String fen, String pgn) {
        return new GameEvent(GameEventType.MOVE, playerId, from, to, promotion, san, fen, pgn, null, null);
    }

    public static GameEvent gameOver(String result, String fen, String pgn) {
        return new GameEvent(GameEventType.GAME_OVER, null, null, null, null, null, fen, pgn, result, null);
    }

    public static GameEvent playerJoined(Long playerId, String playerName) {
        return new GameEvent(GameEventType.PLAYER_JOINED, playerId, null, null, null, null, null, null, null, playerName);
    }

    public static GameEvent error(String message) {
        return new GameEvent(GameEventType.ERROR, null, null, null, null, null, null, null, null, message);
    }

    public static GameEvent resign(Long playerId, String result, String fen, String pgn) {
        return new GameEvent(GameEventType.RESIGN, playerId, null, null, null, null, fen, pgn, result, null);
    }
}
