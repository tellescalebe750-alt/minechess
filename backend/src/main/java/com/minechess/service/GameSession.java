package com.minechess.service;

import com.github.bhlangonijr.chesslib.Board;

public class GameSession {

    private final Board board;
    private final Long whitePlayerId;
    private final String shareCode;
    private Long blackPlayerId;

    public GameSession(String shareCode, Long whitePlayerId, Long blackPlayerId, String fen) {
        this.shareCode = shareCode;
        this.whitePlayerId = whitePlayerId;
        this.blackPlayerId = blackPlayerId;
        this.board = new Board();
        if (fen != null) {
            board.loadFromFen(fen);
        }
    }

    public Board getBoard() {
        return board;
    }

    public Long getWhitePlayerId() {
        return whitePlayerId;
    }

    public Long getBlackPlayerId() {
        return blackPlayerId;
    }

    public void setBlackPlayerId(Long blackPlayerId) {
        this.blackPlayerId = blackPlayerId;
    }

    public String getShareCode() {
        return shareCode;
    }

    public boolean isWhiteTurn() {
        return board.getSideToMove() == com.github.bhlangonijr.chesslib.Side.WHITE;
    }

    public boolean isPlayerTurn(Long playerId) {
        if (isWhiteTurn()) {
            return playerId.equals(whitePlayerId);
        } else {
            return playerId.equals(blackPlayerId);
        }
    }

    public boolean isPlayerInGame(Long playerId) {
        return playerId.equals(whitePlayerId) || playerId.equals(blackPlayerId);
    }
}
