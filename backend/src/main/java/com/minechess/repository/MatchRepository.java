package com.minechess.repository;

import com.minechess.entity.Match;
import com.minechess.entity.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {

    Optional<Match> findByShareCodeAndStatus(String shareCode, MatchStatus status);

    Optional<Match> findByShareCode(String shareCode);

    boolean existsByShareCode(String shareCode);

    @Query("SELECT m FROM Match m WHERE (m.whitePlayer.id = :userId OR m.blackPlayer.id = :userId) AND m.status = 'FINISHED' ORDER BY m.finishedAt DESC")
    List<Match> findFinishedMatchesByUserId(@Param("userId") Long userId);
}
