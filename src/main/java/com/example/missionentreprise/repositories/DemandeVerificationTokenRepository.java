package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.DemandeVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DemandeVerificationTokenRepository extends JpaRepository<DemandeVerificationToken, Long> {
    Optional<DemandeVerificationToken> findByToken(String token);
    Optional<DemandeVerificationToken> findByDemandeIdAndType(Long demandeId, String type);

    @Modifying
    @Query("DELETE FROM DemandeVerificationToken t WHERE t.demande.id = :demandeId")
    void deleteByDemandeId(Long demandeId);
}
