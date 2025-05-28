package com.example.missionentreprise.Services;

import com.example.missionentreprise.entities.Seance;

import java.util.List;
import java.util.Optional;

public interface ISeanceService {
    List<Seance> getAllSeances();
    Optional<Seance> getSeanceById(Long id);
    Seance createSeance(Seance seance);
    Seance updateSeance(Long id, Seance updatedSeance);
    void deleteSeance(Long id);
    List<Seance> getCancelledSeances();

}

