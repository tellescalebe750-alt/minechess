package com.minechess.controller;

import com.minechess.dto.GameEvent;
import com.minechess.dto.MoveMessage;
import com.minechess.entity.Match;
import com.minechess.entity.MatchResult;
import com.minechess.entity.MatchStatus;
import com.minechess.repository.MatchRepository;
import com.minechess.security.StompPrincipal;
import com.minechess.service.ChessEngineService;
import com.minechess.service.GameSession;
import com.minechess.service.GameSessionManager;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.OffsetDateTime;

@Controller
public class GameWebSocketController {

    private final GameSessionManager sessionManager;
    private final ChessEngineService chessEngine;
    private final MatchRepository matchRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public GameWebSocketController(GameSessionManager sessionManager,
                                   ChessEngineService chessEngine,
                                   MatchRepository matchRepository,
                                   SimpMessagingTemplate messagingTemplate) {
        this.sessionManager = sessionManager;
        this.chessEngine = chessEngine;
        this.matchRepository = matchRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/game/{shareCode}/move")
    public void handleMove(@DestinationVariable String shareCode,
                           MoveMessage move,
                           Principal principal) {
        Long userId = getUserId(principal);
        GameSession session = getOrLoadSession(shareCode);

        if (session == null) {
            sendToUser(shareCode, GameEvent.error("Game not found"));
            return;
        }

        if (!session.isPlayerInGame(userId)) {
            sendToUser(shareCode, GameEvent.error("You are not in this game"));
            return;
        }

        if (!session.isPlayerTurn(userId)) {
            sendToUser(shareCode, GameEvent.error("Not your turn"));
            return;
        }

        ChessEngineService.MoveResult result = chessEngine.validateAndApply(
                session.getBoard(), move.from(), move.to(), move.promotion());

        if (!result.valid()) {
            sendToUser(shareCode, GameEvent.error("Invalid move"));
            return;
        }

        // Update database
        Match match = matchRepository.findByShareCode(shareCode).orElse(null);
        if (match != null) {
            match.setFen(result.fen());
            // Build simple PGN by appending moves
            String currentPgn = match.getPgn() != null ? match.getPgn() : "";
            if (!currentPgn.isEmpty()) {
                currentPgn += " ";
            }
            currentPgn += result.san();
            match.setPgn(currentPgn);

            if (result.gameOver()) {
                match.setStatus(MatchStatus.FINISHED);
                match.setFinishedAt(OffsetDateTime.now());
                if (result.checkmate()) {
                    match.setResult("WHITE".equals(result.winner()) ? MatchResult.WHITE_WIN : MatchResult.BLACK_WIN);
                } else {
                    match.setResult(MatchResult.DRAW);
                }
            }
            matchRepository.save(match);
        }

        // Broadcast move to both players
        sendToGame(shareCode, GameEvent.move(userId, move.from(), move.to(), move.promotion(),
                result.san(), result.fen(), match != null ? match.getPgn() : null));

        // If game over, send game over event
        if (result.gameOver()) {
            String gameResult;
            if (result.checkmate()) {
                gameResult = result.winner() + "_WIN";
            } else {
                gameResult = "DRAW";
            }
            sendToGame(shareCode, GameEvent.gameOver(gameResult, result.fen(),
                    match != null ? match.getPgn() : null));
            sessionManager.remove(shareCode);
        }
    }

    @MessageMapping("/game/{shareCode}/resign")
    public void handleResign(@DestinationVariable String shareCode, Principal principal) {
        Long userId = getUserId(principal);
        GameSession session = getOrLoadSession(shareCode);

        if (session == null || !session.isPlayerInGame(userId)) {
            return;
        }

        Match match = matchRepository.findByShareCode(shareCode).orElse(null);
        if (match == null) return;

        // The player who resigns loses
        boolean isWhite = userId.equals(session.getWhitePlayerId());
        MatchResult result = isWhite ? MatchResult.BLACK_WIN : MatchResult.WHITE_WIN;

        match.setStatus(MatchStatus.FINISHED);
        match.setResult(result);
        match.setFinishedAt(OffsetDateTime.now());
        matchRepository.save(match);

        sendToGame(shareCode, GameEvent.resign(userId, result.name(),
                match.getFen(), match.getPgn()));
        sessionManager.remove(shareCode);
    }

    private GameSession getOrLoadSession(String shareCode) {
        GameSession session = sessionManager.get(shareCode);
        if (session == null) {
            Match match = matchRepository.findByShareCode(shareCode).orElse(null);
            if (match != null && match.getStatus() == MatchStatus.IN_PROGRESS) {
                session = sessionManager.getOrCreate(
                        shareCode,
                        match.getWhitePlayer().getId(),
                        match.getBlackPlayer() != null ? match.getBlackPlayer().getId() : null,
                        match.getFen()
                );
            }
        }
        return session;
    }

    private Long getUserId(Principal principal) {
        if (principal instanceof StompPrincipal sp) {
            return sp.getUserId();
        }
        return Long.valueOf(principal.getName());
    }

    private void sendToGame(String shareCode, GameEvent event) {
        messagingTemplate.convertAndSend("/topic/game/" + shareCode, event);
    }

    private void sendToUser(String shareCode, GameEvent event) {
        messagingTemplate.convertAndSend("/topic/game/" + shareCode, event);
    }
}
