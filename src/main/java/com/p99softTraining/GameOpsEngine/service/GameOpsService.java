package com.p99softTraining.GameOpsEngine.service;

import com.p99softTraining.GameOpsEngine.dto.PlayerMatchRequest;
import com.p99softTraining.GameOpsEngine.entity.PlayerMatchStats;
import com.p99softTraining.GameOpsEngine.repository.PlayerMatchStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GameOpsService {

    private final PlayerMatchStatsRepository repository;

    public PlayerMatchStats submitScore(PlayerMatchRequest request) {

        boolean suspicious =
                request.getKills() > 100 ||
                        request.getScore() > 50000 ||
                        (request.getMatchDuration() < 90
                                && request.getScore() > 10000);

        PlayerMatchStats stats = PlayerMatchStats.builder()
                .playerId(request.getPlayerId())
                .matchId(request.getMatchId())
                .region(request.getRegion())
                .score(request.getScore())
                .kills(request.getKills())
                .deaths(request.getDeaths())
                .ping(request.getPing())
                .matchDuration(request.getMatchDuration())
                .suspiciousFlag(suspicious)
                .build();

        return repository.save(stats);
    }

    public List<PlayerMatchStats> getLeaderboard() {

        return repository.findBySuspiciousFlagFalse()
                .stream()
                .sorted(
                        Comparator.comparing(
                                        PlayerMatchStats::getScore
                                ).reversed()
                                .thenComparing(
                                        PlayerMatchStats::getDeaths
                                )
                                .thenComparing(
                                        PlayerMatchStats::getKills,
                                        Comparator.reverseOrder()
                                )
                )
                .toList();
    }

    public List<PlayerMatchStats> getFlaggedPlayers() {
        return repository.findBySuspiciousFlagTrue();
    }
}
