package com.p99softTraining.GameOpsEngine.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchmakingResponse {

    private String playerId;

    private String region;

    private Integer score;

    private Integer ping;
}
