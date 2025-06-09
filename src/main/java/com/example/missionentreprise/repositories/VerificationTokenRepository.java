package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);
    Optional<VerificationToken> findByUtilisateurIdAndType(Long utilisateurId, String type);

    @Modifying
    @Transactional
    @Query("DELETE FROM VerificationToken v WHERE v.utilisateur.id = :utilisateurId AND v.type = :type")
    void deleteByUtilisateurIdAndType(Long utilisateurId, String type);
    List<VerificationToken> findAllByUtilisateurIdAndType(Long utilisateurId, String type);

}