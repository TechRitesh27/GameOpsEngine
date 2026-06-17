package com.p99softTraining.GameOpsEngine.dto;

import lombok.Data;

@Data
public class PlayerMatchRequest {

    private String playerId;
    private String matchId;
    private String region;
    private Integer score;
    private Integer kills;
    private Integer deaths;
    private Integer ping;
    private Integer matchDuration;
}
