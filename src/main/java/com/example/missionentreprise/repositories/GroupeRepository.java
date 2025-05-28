package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.Groupe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GroupeRepository extends JpaRepository<Groupe, Long> {
    // Add custom methods if needed
}