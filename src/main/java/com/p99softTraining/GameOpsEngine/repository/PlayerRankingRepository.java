package com.p99softTraining.GameOpsEngine.repository;


import com.p99softTraining.GameOpsEngine.entity.PlayerRanking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRankingRepository
        extends JpaRepository<PlayerRanking, String> {

    Page<PlayerRanking>
    findByConfirmedSuspiciousFalseOrderByTotalScoreDescTotalDeathsAscTotalKillsDesc(
            Pageable pageable
    );

    Page<PlayerRanking>
    findByRegionAndConfirmedSuspiciousFalseOrderByTotalScoreDescTotalDeathsAscTotalKillsDesc(
            String region,
            Pageable pageable
    );
}
