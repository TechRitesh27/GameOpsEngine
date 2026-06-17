package com.p99softTraining.GameOpsEngine.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardResponse {

    private String playerId;

    private String region;

    private Integer totalScore;

    private Integer totalKills;

    private Integer totalDeaths;

    private Integer totalMatches;
}
