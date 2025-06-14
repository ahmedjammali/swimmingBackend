package com.example.missionentreprise.Services;

import com.example.missionentreprise.entities.Bassin;
import com.example.missionentreprise.repositories.BassinRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BassinServiceImp implements IBassinService {

    @Autowired
    private BassinRepository bassinRepository;

    @Override
    public Bassin addBassin(Bassin bassin) {
        return bassinRepository.save(bassin);
    }

    @Override
    public Bassin updateBassin(Long id, Bassin bassin) {
        Optional<Bassin> existing = bassinRepository.findById(id);
        if (existing.isPresent()) {
            Bassin b = existing.get();
            b.setNom(bassin.getNom());
            b.setAdresse(bassin.getAdresse());
            b.setNombreCouloirs(bassin.getNombreCouloirs());
            b.setProfondeur(bassin.getProfondeur());
            b.setLongueur(bassin.getLongueur());
            return bassinRepository.save(b);
        } else {
            return null;
        }
    }

    @Override
    public void deleteBassin(Long id) {
        bassinRepository.deleteById(id);
    }

    @Override
    public Bassin getBassinById(Long id) {
        return bassinRepository.findById(id).orElse(null);
    }

    @Override
    public List<Bassin> getAllBassins() {
        return bassinRepository.findAll();
    }

    @Override
    public long countPools() {
        return bassinRepository.count();
    }
}