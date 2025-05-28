package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.Nageur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NageurRepository extends JpaRepository<Nageur, Long> {
    // Find nageurs by groupe id
    List<Nageur> findByGroupeId(Long groupeId);

    // Find nageurs by club
    List<Nageur> findByClub(String club);

    // Find nageurs by niveau
    List<Nageur> findByNiveau(String niveau);
}