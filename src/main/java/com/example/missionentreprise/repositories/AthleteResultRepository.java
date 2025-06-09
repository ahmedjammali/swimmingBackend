package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.AthleteResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AthleteResultRepository extends JpaRepository<AthleteResult, Long> {
    @Query("SELECT DISTINCT a.club FROM AthleteResult a WHERE a.nation = 'TUN' AND a.club IS NOT NULL ORDER BY a.club")
    List<String> findDistinctClubsByNationTun();
}