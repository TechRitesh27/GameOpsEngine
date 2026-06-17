package com.p99softTraining.GameOpsEngine.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "player_match_stats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerMatchStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String playerId;

    private String matchId;

    private String region;

    private Integer score;

    private Integer kills;

    private Integer deaths;

    private Integer ping;

    private Integer matchDuration;

    private Boolean suspiciousFlag;

    private Double suspicionScore;

    private Integer warningCount;

    private Boolean confirmedSuspicious;
}
