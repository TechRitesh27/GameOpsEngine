package com.p99softTraining.GameOpsEngine.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "player_rankings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerRanking {

    @Id
    private String playerId;

    private String region;

    private Integer totalScore;

    private Integer totalKills;

    private Integer totalDeaths;

    private Integer totalMatches;

    private Boolean confirmedSuspicious;
}
