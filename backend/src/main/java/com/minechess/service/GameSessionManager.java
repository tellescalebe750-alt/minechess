package com.minechess.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class GameSessionManager {

    private final ConcurrentHashMap<String, GameSession> sessions = new ConcurrentHashMap<>();

    public GameSession getOrCreate(String shareCode, Long whitePlayerId, Long blackPlayerId, String fen) {
        return sessions.computeIfAbsent(shareCode,
                code -> new GameSession(code, whitePlayerId, blackPlayerId, fen));
    }

    public GameSession get(String shareCode) {
        return sessions.get(shareCode);
    }

    public void remove(String shareCode) {
        sessions.remove(shareCode);
    }
}
