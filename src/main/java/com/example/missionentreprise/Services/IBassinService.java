package com.example.missionentreprise.Services;

import com.example.missionentreprise.entities.Bassin;

import java.util.List;

public interface IBassinService {

    Bassin addBassin(Bassin bassin);

    Bassin updateBassin(Long id, Bassin bassin);

    void deleteBassin(Long id);

    Bassin getBassinById(Long id);

    List<Bassin> getAllBassins();
    public long countPools() ;

    }
