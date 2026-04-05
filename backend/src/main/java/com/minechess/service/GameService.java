package com.minechess.service;

import com.minechess.dto.*;
import com.minechess.entity.Match;
import com.minechess.entity.MatchResult;
import com.minechess.entity.MatchStatus;
import com.minechess.entity.User;
import com.minechess.repository.MatchRepository;
import com.minechess.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GameService {

    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final ShareCodeGenerator shareCodeGenerator;

    public GameService(MatchRepository matchRepository,
                       UserRepository userRepository,
                       ShareCodeGenerator shareCodeGenerator) {
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.shareCodeGenerator = shareCodeGenerator;
    }

    @Transactional
    public CreateGameResponse createGame(Long userId) {
        User user = userRepository.getReferenceById(userId);
        String shareCode = shareCodeGenerator.generate();

        Match match = new Match();
        match.setWhitePlayer(user);
        match.setShareCode(shareCode);
        match.setStatus(MatchStatus.WAITING);
        matchRepository.save(match);

        return new CreateGameResponse(match.getId(), shareCode);
    }

    @Transactional
    public JoinGameResponse joinGame(Long userId, String shareCode) {
        Match match = matchRepository.findByShareCodeAndStatus(shareCode.toUpperCase(), MatchStatus.WAITING)
                .orElseThrow(() -> new IllegalArgumentException("Game not found or already started"));

        if (match.getWhitePlayer().getId().equals(userId)) {
            throw new IllegalStateException("Cannot join your own game");
        }

        User blackPlayer = userRepository.getReferenceById(userId);
        match.setBlackPlayer(blackPlayer);
        match.setStatus(MatchStatus.IN_PROGRESS);
        matchRepository.save(match);

        User whitePlayer = match.getWhitePlayer();
        return new JoinGameResponse(
                match.getId(),
                match.getShareCode(),
                toUserDto(whitePlayer),
                toUserDto(blackPlayer)
        );
    }

    @Transactional(readOnly = true)
    public GameDetailsResponse getGameDetails(String shareCode) {
        Match match = matchRepository.findByShareCode(shareCode.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Game not found"));

        return new GameDetailsResponse(
                match.getId(),
                match.getShareCode(),
                match.getStatus().name(),
                match.getFen(),
                toUserDto(match.getWhitePlayer()),
                match.getBlackPlayer() != null ? toUserDto(match.getBlackPlayer()) : null
        );
    }

    @Transactional(readOnly = true)
    public List<MatchHistoryDto> getMatchHistory(Long userId) {
        List<Match> matches = matchRepository.findFinishedMatchesByUserId(userId);

        return matches.stream().map(match -> {
            boolean isWhite = match.getWhitePlayer().getId().equals(userId);
            User opponent = isWhite ? match.getBlackPlayer() : match.getWhitePlayer();

            String resultForUser;
            if (match.getResult() == MatchResult.DRAW) {
                resultForUser = "DRAW";
            } else if ((match.getResult() == MatchResult.WHITE_WIN && isWhite)
                    || (match.getResult() == MatchResult.BLACK_WIN && !isWhite)) {
                resultForUser = "WIN";
            } else {
                resultForUser = "LOSS";
            }

            return new MatchHistoryDto(
                    match.getId(),
                    opponent != null ? opponent.getName() : "Unknown",
                    opponent != null ? opponent.getAvatarUrl() : null,
                    resultForUser,
                    isWhite ? "WHITE" : "BLACK",
                    match.getFinishedAt(),
                    match.getPgn()
            );
        }).toList();
    }

    private UserDto toUserDto(User user) {
        if (user == null) return null;
        return new UserDto(user.getId(), user.getName(), user.getEmail(), user.getAvatarUrl());
    }
}
