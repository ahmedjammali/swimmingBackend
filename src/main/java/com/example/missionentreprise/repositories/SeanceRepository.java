package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.Seance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeanceRepository extends JpaRepository<Seance, Long> {
    List<Seance> findByEstAnnuleeTrue();
}
