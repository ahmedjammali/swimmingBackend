package com.example.missionentreprise.Services;

import com.example.missionentreprise.entities.Entraineur;
import com.example.missionentreprise.repositories.EntraineurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EntraineurService implements IEntraineurService {

    @Autowired
    private EntraineurRepository entraineurRepository;

    @Override
    public Entraineur addEntraineur(Entraineur entraineur) {
        // Vous pouvez ajouter des validations ici si nécessaire
        return entraineurRepository.save(entraineur);
    }

    @Override
    public Entraineur updateEntraineur(Long id, Entraineur entraineur) {
        Optional<Entraineur> existing = entraineurRepository.findById(id);
        if (existing.isPresent()) {
            Entraineur e = existing.get();
            // Mise à jour des champs hérités de Utilisateur
            e.setNom(entraineur.getNom());
            e.setPrenom(entraineur.getPrenom());
            e.setEmail(entraineur.getEmail());
            e.setMotDePasse(entraineur.getMotDePasse());
            e.setTelephone(entraineur.getTelephone());
            e.setDateInscription(entraineur.getDateInscription());
            e.setImage(entraineur.getImage());

            // Mise à jour des champs spécifiques à Entraineur
            e.setSpecialite(entraineur.getSpecialite());
            e.setCertification(entraineur.getCertification());
            e.setClub(entraineur.getClub());

            return entraineurRepository.save(e);
        } else {
            return null;
        }
    }

    @Override
    public void deleteEntraineur(Long id) {
        entraineurRepository.deleteById(id);
    }

    @Override
    public Entraineur getEntraineurById(Long id) {
        return entraineurRepository.findById(id).orElse(null);
    }

    @Override
    public List<Entraineur> getAllEntraineurs() {
        return entraineurRepository.findAll();
    }

    @Override
    public List<Entraineur> getEntraineursBySpecialite(String specialite) {
        return entraineurRepository.findBySpecialite(specialite);
    }

    @Override
    public List<Entraineur> getEntraineursByClub(String club) {
        return entraineurRepository.findByClub(club);
    }

    @Override
    public Entraineur getEntraineurByEmail(String email) {
        return entraineurRepository.findByEmail(email);
    }
}