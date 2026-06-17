package com.p99softTraining.GameOpsEngine.service;

import com.p99softTraining.GameOpsEngine.dto.LeaderboardResponse;
import com.p99softTraining.GameOpsEngine.dto.MatchmakingResponse;
import com.p99softTraining.GameOpsEngine.dto.PlayerMatchRequest;
import com.p99softTraining.GameOpsEngine.entity.PlayerMatchStats;
import com.p99softTraining.GameOpsEngine.entity.PlayerRanking;
import com.p99softTraining.GameOpsEngine.repository.PlayerMatchStatsRepository;
import com.p99softTraining.GameOpsEngine.repository.PlayerRankingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GameOpsService {

    private final PlayerMatchStatsRepository repository;

    private final PlayerRankingRepository rankingRepository;

    public PlayerMatchStats submitScore(
            PlayerMatchRequest request
    ) {

        double suspicionScore = 0;

        // 1. STATIC RULE VALIDATION

        if (request.getKills() > 100) {
            suspicionScore += 40;
        }

        if (request.getScore() > 50000) {
            suspicionScore += 40;
        }

        if (request.getMatchDuration() < 90
                && request.getScore() > 10000) {

            suspicionScore += 30;
        }

        // 2. GLOBAL RECENT STATISTICS

        List<PlayerMatchStats> recentGlobalMatches =
                repository.findTop100ByOrderByIdDesc();

        double avgGlobalScore =
                recentGlobalMatches.stream()
                        .mapToInt(PlayerMatchStats::getScore)
                        .average()
                        .orElse(0);

        double avgGlobalKills =
                recentGlobalMatches.stream()
                        .mapToInt(PlayerMatchStats::getKills)
                        .average()
                        .orElse(0);

        if (avgGlobalScore > 0
                && request.getScore() > avgGlobalScore * 3) {

            suspicionScore += 20;
        }

        if (avgGlobalKills > 0
                && request.getKills() > avgGlobalKills * 4) {

            suspicionScore += 20;
        }

        // 3. PLAYER RECENT HISTORY ANALYSIS

        List<PlayerMatchStats> recentPlayerMatches =
                repository.findTop10ByPlayerIdOrderByIdDesc(
                        request.getPlayerId()
                );

        double avgPlayerScore =
                recentPlayerMatches.stream()
                        .mapToInt(PlayerMatchStats::getScore)
                        .average()
                        .orElse(0);

        double avgPlayerKills =
                recentPlayerMatches.stream()
                        .mapToInt(PlayerMatchStats::getKills)
                        .average()
                        .orElse(0);

        if (avgPlayerScore > 0
                && request.getScore() > avgPlayerScore * 4) {

            suspicionScore += 30;
        }

        if (avgPlayerKills > 0
                && request.getKills() > avgPlayerKills * 4) {

            suspicionScore += 30;
        }

        // 4. EDGE CASE HANDLING

        boolean suspiciousFlag = false;

        boolean confirmedSuspicious = false;

        int warningCount = 0;

        if (suspicionScore >= 70) {

            suspiciousFlag = true;

            long previousWarnings =
                    recentPlayerMatches.stream()
                            .filter(PlayerMatchStats::getSuspiciousFlag)
                            .count();

            warningCount = (int) previousWarnings + 1;

            // Confirm suspicious after repeated behavior
            if (warningCount >= 2) {
                confirmedSuspicious = true;
            }
        }

        // 5. SAVE MATCH HISTORY

        PlayerMatchStats stats =
                PlayerMatchStats.builder()
                        .playerId(request.getPlayerId())
                        .matchId(request.getMatchId())
                        .region(request.getRegion())
                        .score(request.getScore())
                        .kills(request.getKills())
                        .deaths(request.getDeaths())
                        .ping(request.getPing())
                        .matchDuration(request.getMatchDuration())
                        .suspiciousFlag(suspiciousFlag)
                        .suspicionScore(suspicionScore)
                        .warningCount(warningCount)
                        .confirmedSuspicious(
                                confirmedSuspicious
                        )
                        .build();

        PlayerMatchStats savedMatch =
                repository.save(stats);

        // 6. UPDATE AGGREGATED LEADERBOARD

        PlayerRanking ranking =
                rankingRepository.findById(
                        request.getPlayerId()
                ).orElse(

                        PlayerRanking.builder()
                                .playerId(request.getPlayerId())
                                .region(request.getRegion())
                                .totalScore(0)
                                .totalKills(0)
                                .totalDeaths(0)
                                .totalMatches(0)
                                .confirmedSuspicious(false)
                                .build()
                );

        ranking.setTotalScore(
                ranking.getTotalScore()
                        + request.getScore()
        );

        ranking.setTotalKills(
                ranking.getTotalKills()
                        + request.getKills()
        );

        ranking.setTotalDeaths(
                ranking.getTotalDeaths()
                        + request.getDeaths()
        );

        ranking.setTotalMatches(
                ranking.getTotalMatches()
                        + 1
        );

        ranking.setConfirmedSuspicious(
                confirmedSuspicious
        );

        rankingRepository.save(ranking);

        return savedMatch;
    }

    // GLOBAL LEADERBOARD

    public Page<LeaderboardResponse>
    getGlobalLeaderboard(
            Pageable pageable
    ) {

        return rankingRepository
                .findByConfirmedSuspiciousFalseOrderByTotalScoreDescTotalDeathsAscTotalKillsDesc(
                        pageable
                )
                .map(ranking ->

                        LeaderboardResponse.builder()
                                .playerId(ranking.getPlayerId())
                                .region(ranking.getRegion())
                                .totalScore(ranking.getTotalScore())
                                .totalKills(ranking.getTotalKills())
                                .totalDeaths(ranking.getTotalDeaths())
                                .totalMatches(ranking.getTotalMatches())
                                .build()
                );
    }

    // REGION LEADERBOARD

    public Page<LeaderboardResponse>
    getRegionLeaderboard(
            String region,
            Pageable pageable
    ) {

        return rankingRepository
                .findByRegionAndConfirmedSuspiciousFalseOrderByTotalScoreDescTotalDeathsAscTotalKillsDesc(
                        region,
                        pageable
                )
                .map(ranking ->

                        LeaderboardResponse.builder()
                                .playerId(ranking.getPlayerId())
                                .region(ranking.getRegion())
                                .totalScore(ranking.getTotalScore())
                                .totalKills(ranking.getTotalKills())
                                .totalDeaths(ranking.getTotalDeaths())
                                .totalMatches(ranking.getTotalMatches())
                                .build()
                );
    }

    // FLAGGED PLAYERS

    public List<PlayerMatchStats>
    getFlaggedPlayers() {

        return repository.findBySuspiciousFlagTrue();
    }

    // MATCHMAKING

    public List<MatchmakingResponse>
    getMatchmakingPlayers(
            String region
    ) {

        return repository.findByRegion(region)
                .stream()

                .filter(player ->
                        !player.getSuspiciousFlag()
                )

                .filter(player ->
                        player.getPing() < 100
                )

                .sorted(
                        Comparator.comparing(
                                PlayerMatchStats::getScore
                        ).reversed()
                )

                .map(player ->

                        new MatchmakingResponse(
                                player.getPlayerId(),
                                player.getRegion(),
                                player.getScore(),
                                player.getPing()
                        )
                )
                .toList();
    }
}