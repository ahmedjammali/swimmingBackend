package com.example.missionentreprise.repositories;


import com.example.missionentreprise.entities.CompetitionEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface CompetitionEventRepository extends JpaRepository<CompetitionEvent, Long> {

    // Get result counts without loading full entities
    @Query("SELECT ce.id, COUNT(ar.id) FROM CompetitionEvent ce LEFT JOIN ce.results ar GROUP BY ce.id")
    List<Object[]> findResultCounts();

    // Get medal counts by type
    @Query("SELECT COUNT(m.id) FROM Medal m WHERE m.type = :type")
    Long countMedalsByType(String type);

    // Get medal counts by club
    @Query("SELECT ar.club, COUNT(m.id) FROM AthleteResult ar JOIN ar.medal m WHERE ar.club IS NOT NULL GROUP BY ar.club")
    List<Object[]> findMedalCountsByClub();

    // Get medal counts by nation
    @Query("SELECT ar.nation, COUNT(m.id) FROM AthleteResult ar JOIN ar.medal m WHERE ar.nation IS NOT NULL GROUP BY ar.nation")
    List<Object[]> findMedalCountsByNation();

    // Get top athletes by medal count
    @Query("SELECT ar.fullName, ar.club, ar.nation, COUNT(m.id) as medalCount, " +
            "SUM(CASE WHEN m.type = 'GOLD' THEN 3 WHEN m.type = 'SILVER' THEN 2 WHEN m.type = 'BRONZE' THEN 1 ELSE 0 END) as medalScore " +
            "FROM AthleteResult ar JOIN ar.medal m " +
            "WHERE ar.fullName IS NOT NULL " +
            "GROUP BY ar.fullName, ar.club, ar.nation " +
            "ORDER BY medalScore DESC, medalCount DESC")
    List<Object[]> findTopAthletesByMedals();

    // Get club performance summary
    @Query("SELECT ar.club, COUNT(DISTINCT ar.fullName) as athleteCount, COUNT(m.id) as medalCount, " +
            "SUM(CASE WHEN m.type = 'GOLD' THEN 1 ELSE 0 END) as goldCount, " +
            "SUM(CASE WHEN m.type = 'SILVER' THEN 1 ELSE 0 END) as silverCount, " +
            "SUM(CASE WHEN m.type = 'BRONZE' THEN 1 ELSE 0 END) as bronzeCount " +
            "FROM AthleteResult ar LEFT JOIN ar.medal m " +
            "WHERE ar.club IS NOT NULL " +
            "GROUP BY ar.club " +
            "ORDER BY medalCount DESC")
    List<Object[]> findClubPerformanceSummary();

    // Get simple event summaries without loading full result data
    @Query("SELECT ce.id, ce.title, SIZE(ce.results) FROM CompetitionEvent ce")
    List<Object[]> findEventSummaries();
}