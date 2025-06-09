package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.CompetitionEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompetitionEventRepository extends JpaRepository<CompetitionEvent, Long> {
}
