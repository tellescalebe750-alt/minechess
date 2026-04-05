package com.minechess.controller;

import com.minechess.dto.*;
import com.minechess.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/games")
    public ResponseEntity<CreateGameResponse> createGame(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(gameService.createGame(userId));
    }

    @PostMapping("/games/join")
    public ResponseEntity<JoinGameResponse> joinGame(Authentication authentication,
                                                     @Valid @RequestBody JoinGameRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(gameService.joinGame(userId, request.shareCode()));
    }

    @GetMapping("/games/{shareCode}")
    public ResponseEntity<GameDetailsResponse> getGameDetails(@PathVariable String shareCode) {
        return ResponseEntity.ok(gameService.getGameDetails(shareCode));
    }

    @GetMapping("/matches/history")
    public ResponseEntity<List<MatchHistoryDto>> getMatchHistory(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(gameService.getMatchHistory(userId));
    }
}
