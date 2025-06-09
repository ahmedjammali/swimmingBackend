package com.example.missionentreprise.controllers;

import com.example.missionentreprise.Services.AttendanceService;
import com.example.missionentreprise.dtos.AttendanceStatisticsDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/attendance")
    public AttendanceStatisticsDTO getAttendanceStats() {
        return attendanceService.getStatistics();
    }
}
