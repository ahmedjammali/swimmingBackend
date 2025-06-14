package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.Medal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedalRepository extends JpaRepository<Medal, Long> {

    // Find all medals by type
    List<Medal> findByType(Medal.MedalType type);

    // Find medals by athlete's club
    @Query("SELECT m FROM Medal m JOIN m.athleteResult ar WHERE ar.club = :club")
    List<Medal> findByAthleteClub(String club);

    // Find medals by athlete's nation
    @Query("SELECT m FROM Medal m JOIN m.athleteResult ar WHERE ar.nation = :nation")
    List<Medal> findByAthleteNation(String nation);

    // Find medals by event title
    List<Medal> findByEventTitle(String eventTitle);

    // Count medals by type
    @Query("SELECT COUNT(m) FROM Medal m WHERE m.type = :type")
    Long countByType(Medal.MedalType type);

    // Find medals by athlete name
    @Query("SELECT m FROM Medal m JOIN m.athleteResult ar WHERE ar.fullName = :athleteName")
    List<Medal> findByAthleteName(String athleteName);

}

