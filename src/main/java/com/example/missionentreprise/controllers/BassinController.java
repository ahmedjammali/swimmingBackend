package com.example.missionentreprise.controllers;

import com.example.missionentreprise.Services.IBassinService;
import com.example.missionentreprise.entities.Bassin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/bassins")
public class BassinController {

    @Autowired
    private IBassinService bassinService;

    @PostMapping
    public Bassin createBassin(@RequestBody Bassin bassin) {
        return bassinService.addBassin(bassin);
    }

    @GetMapping
    public List<Bassin> getAllBassins() {
        return bassinService.getAllBassins();
    }

    @GetMapping("/{id}")
    public Bassin getBassinById(@PathVariable Long id) {
        return bassinService.getBassinById(id);
    }

    @PutMapping("/{id}")
    public Bassin updateBassin(@PathVariable Long id, @RequestBody Bassin bassin) {
        return bassinService.updateBassin(id, bassin);
    }

    @DeleteMapping("/{id}")
    public void deleteBassin(@PathVariable Long id) {
        bassinService.deleteBassin(id);
    }
    @GetMapping("/count")
    public long getBassinCount() {
        return bassinService.countPools();
    }
}
