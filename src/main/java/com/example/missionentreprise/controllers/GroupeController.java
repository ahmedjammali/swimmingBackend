package com.example.missionentreprise.controllers;

import com.example.missionentreprise.dtos.GroupeRequestDTO;
import com.example.missionentreprise.dtos.GroupeResponseDTO;
import com.example.missionentreprise.Services.IGroupeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groupes")
public class GroupeController {

    private final IGroupeService groupeService;

    public GroupeController(IGroupeService groupeService) {
        this.groupeService = groupeService;
    }

    @PostMapping
    public GroupeResponseDTO create(@RequestBody GroupeRequestDTO dto) {
        return groupeService.addGroupe(dto);
    }

    @GetMapping("/{id}")
    public GroupeResponseDTO getById(@PathVariable Long id) {
        return groupeService.getGroupeById(id);
    }

    @GetMapping
    public List<GroupeResponseDTO> getAll() {
        return groupeService.getAllGroupes();
    }

    @PutMapping("/{id}")
    public GroupeResponseDTO update(@PathVariable Long id, @RequestBody GroupeRequestDTO dto) {
        return groupeService.updateGroupe(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        groupeService.deleteGroupe(id);
    }

    @GetMapping("/count")
    public long getGroupeCount() {
        return groupeService.countGroups();
    }
}
