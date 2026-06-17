package com.p99softTraining.GameOpsEngine.controller;

import com.p99softTraining.GameOpsEngine.dto.PlayerMatchRequest;
import com.p99softTraining.GameOpsEngine.entity.PlayerMatchStats;
import com.p99softTraining.GameOpsEngine.service.GameOpsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gameops")
@RequiredArgsConstructor
public class GameOpsController {

    private final GameOpsService service;

    @PostMapping("/submit-score")
    public PlayerMatchStats submitScore(
            @RequestBody PlayerMatchRequest request
    ) {
        return service.submitScore(request);
    }

    @GetMapping("/leaderboard")
    public List<PlayerMatchStats> getLeaderboard() {
        return service.getLeaderboard();
    }

    @GetMapping("/flagged-players")
    public List<PlayerMatchStats> getFlaggedPlayers() {
        return service.getFlaggedPlayers();
    }
}
