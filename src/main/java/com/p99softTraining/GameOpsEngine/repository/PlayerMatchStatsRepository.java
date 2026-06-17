package com.p99softTraining.GameOpsEngine.repository;

import com.p99softTraining.GameOpsEngine.entity.PlayerMatchStats;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerMatchStatsRepository
        extends JpaRepository<PlayerMatchStats, Long> {

    List<PlayerMatchStats> findBySuspiciousFlagFalse();

    List<PlayerMatchStats> findBySuspiciousFlagTrue();

    List<PlayerMatchStats> findByPlayerId(String playerId);

    List<PlayerMatchStats> findTop10ByPlayerIdOrderByIdDesc(
            String playerId
    );

    List<PlayerMatchStats> findTop100ByOrderByIdDesc();
    List<PlayerMatchStats> findByRegion(String region);
}
