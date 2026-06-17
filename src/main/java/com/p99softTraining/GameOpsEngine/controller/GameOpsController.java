package com.p99softTraining.GameOpsEngine.controller;

import com.p99softTraining.GameOpsEngine.dto.LeaderboardResponse;
import com.p99softTraining.GameOpsEngine.dto.MatchmakingResponse;
import com.p99softTraining.GameOpsEngine.dto.PlayerMatchRequest;
import com.p99softTraining.GameOpsEngine.entity.PlayerMatchStats;
import com.p99softTraining.GameOpsEngine.service.GameOpsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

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

//    @GetMapping("/leaderboard")
//    public List<PlayerMatchStats> getLeaderboard() {
//        return service.getLeaderboard();
//    }

    @GetMapping("/flagged-players")
    public List<PlayerMatchStats> getFlaggedPlayers() {
        return service.getFlaggedPlayers();
    }

//    Global LeaderBoard
    @GetMapping("/leaderboard/global")
    public Page<LeaderboardResponse>
    getGlobalLeaderboard(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size
    ) {

        return service.getGlobalLeaderboard(
                PageRequest.of(page, size)
        );
    }

//    Regional Leaderboard
    @GetMapping("/leaderboard/region")
    public Page<LeaderboardResponse>
    getRegionLeaderboard(

            @RequestParam String region,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size
    ) {

        return service.getRegionLeaderboard(
                region,
                PageRequest.of(page, size)
        );
    }

    // Matchmaking API
    @GetMapping("/matchmaking")
    public List<MatchmakingResponse>
    getMatchmakingPlayers(

            @RequestParam String region
    ) {

        return service.getMatchmakingPlayers(
                region
        );
    }
}
