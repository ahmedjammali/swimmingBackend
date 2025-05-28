package com.example.missionentreprise.Services;

import com.example.missionentreprise.entities.*;
import com.example.missionentreprise.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
@Service
public class SeanceServiceImp implements ISeanceService {

    @Autowired
    private SeanceRepository seanceRepository;

    @Autowired
    private EntraineurRepository entraineurRepository;

    @Autowired
    private GroupeRepository groupeRepository;

    @Override
    public List<Seance> getAllSeances() {
        return seanceRepository.findAll();
    }

    @Override
    public Optional<Seance> getSeanceById(Long id) {
        return seanceRepository.findById(id);
    }

    @Override
    public Seance createSeance(Seance seance) {
        Long entraineurId = seance.getEntraineur().getId();
        Entraineur entraineur = entraineurRepository.findById(entraineurId)
                .orElseThrow(() -> new RuntimeException("Entraîneur non trouvé avec ID: " + entraineurId));
        seance.setEntraineur(entraineur);


        return seanceRepository.save(seance);
    }

    @Override
    public Seance updateSeance(Long id, Seance updatedSeance) {
        return seanceRepository.findById(id).map(existing -> {
            existing.setTitre(updatedSeance.getTitre());
            existing.setDateDebut(updatedSeance.getDateDebut());
            existing.setDateFin(updatedSeance.getDateFin());
            existing.setDescription(updatedSeance.getDescription());
            existing.setCapaciteMax(updatedSeance.getCapaciteMax());
            existing.setEstAnnulee(updatedSeance.isEstAnnulee());
            existing.setClub(updatedSeance.getClub());
            existing.setEntraineur(updatedSeance.getEntraineur());
            existing.setBassin(updatedSeance.getBassin());
            existing.setParticipants(updatedSeance.getParticipants());
            return seanceRepository.save(existing);
        }).orElse(null);
    }

    @Override
    public void deleteSeance(Long id) {
        seanceRepository.deleteById(id);
    }
    @Override
    public List<Seance> getCancelledSeances() {
        return seanceRepository.findByEstAnnuleeTrue();
    }
}