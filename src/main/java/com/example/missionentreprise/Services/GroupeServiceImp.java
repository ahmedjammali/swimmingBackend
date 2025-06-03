package com.example.missionentreprise.Services;

import com.example.missionentreprise.entities.Groupe;
import com.example.missionentreprise.entities.Nageur;
import com.example.missionentreprise.repositories.GroupeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GroupeServiceImp implements IGroupeService {

    private final GroupeRepository groupeRepository;

    public GroupeServiceImp(GroupeRepository groupeRepository) {
        this.groupeRepository = groupeRepository;
    }


    @Override
    public Groupe createGroupe(Groupe groupe) {
        return groupeRepository.save(groupe);
    }

    @Override
    public Groupe updateGroupe(Long id, Groupe groupe) {
        return groupeRepository.findById(id).map(existing -> {
            existing.setNom(groupe.getNom());
            existing.setNiveau(groupe.getNiveau());
            existing.setCapaciteMax(groupe.getCapaciteMax());
            existing.setClub(groupe.getClub());
            existing.setNageurs(groupe.getNageurs());
            return groupeRepository.save(existing);
        }).orElse(null);
    }

    @Override
    public void deleteGroupe(Long id) {
        groupeRepository.deleteById(id);
    }

    @Override
    public Groupe getGroupeById(Long id) {
        return groupeRepository.findById(id).orElse(null);
    }

    @Override
    public List<Groupe> getAllGroupes() {
        return groupeRepository.findAll();
    }

    @Override
    public Groupe ajouterNageursAuGroupe(Long groupeId, List<Nageur> nageurs) {
        Optional<Groupe> optionalGroupe = groupeRepository.findById(groupeId);
        if (optionalGroupe.isPresent()) {
            Groupe groupe = optionalGroupe.get();

            if (groupe.getNageurs().size() + nageurs.size() <= groupe.getCapaciteMax()) {
                groupe.getNageurs().addAll(nageurs);
                return groupeRepository.save(groupe);
            } else {
                throw new IllegalArgumentException("Capacité maximale du groupe atteinte");
            }
        } else {
            throw new RuntimeException("Groupe non trouvé avec id : " + groupeId);
        }
    }
    @Override
    public List<Groupe> getGroupesByClub(String club) {
        return groupeRepository.findByClub(club);
    }

}