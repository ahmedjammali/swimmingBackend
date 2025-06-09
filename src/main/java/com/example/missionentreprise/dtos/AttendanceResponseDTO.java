package com.example.missionentreprise.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponseDTO {
    private Long id;
    private Long nageurId;
    private String nageurNom;
    private Long seanceId;
    private Boolean isPresent;

    public AttendanceResponseDTO(Long id, Long nageurId, Long seanceId, Boolean isPresent) {
        this.id = id;
        this.nageurId = nageurId;
        this.seanceId = seanceId;
        this.isPresent = isPresent;
    }

}
