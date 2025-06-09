package com.example.missionentreprise.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AttendanceStatisticsDTO {
    private long total;
    private long presents;
    private long absents;
    private double presenceRate; // en pourcentage
}
