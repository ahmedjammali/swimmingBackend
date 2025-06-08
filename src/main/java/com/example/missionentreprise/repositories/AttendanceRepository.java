package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
        List<Attendance> findBySeanceId(Long seanceId);
    }

