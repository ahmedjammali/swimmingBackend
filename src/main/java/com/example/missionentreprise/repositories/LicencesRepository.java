package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.Licences;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LicencesRepository extends JpaRepository<Licences, Long> {
    Optional<Licences> findByCodeAndUsedFalse(String code);
    boolean existsByCode(String code);
}
