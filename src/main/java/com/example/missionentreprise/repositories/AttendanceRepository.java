package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.Attendance;
import com.example.missionentreprise.entities.Seance;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
        List<Attendance> findBySeanceId(Long seanceId);
    void deleteBySeance(Seance seance);
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.isPresent = true")
    long countPresent();

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.isPresent = false")
    long countAbsent();

    @Query("SELECT COUNT(a) FROM Attendance a")
    long countTotal();

}

