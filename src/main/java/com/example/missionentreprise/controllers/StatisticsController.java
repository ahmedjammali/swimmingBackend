package com.example.missionentreprise.controllers;

import com.example.missionentreprise.Services.AttendanceService;
import com.example.missionentreprise.Services.StatisticsService;
import com.example.missionentreprise.dtos.AttendanceStatisticsDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/attendance")
    public AttendanceStatisticsDTO getAttendanceStats() {
        return attendanceService.getStatistics();
    }


    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverallStatistics() {
        try {
            Map<String, Object> stats = statisticsService.getOverallStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/top-performers")
    public ResponseEntity<List<Map<String, Object>>> getTopPerformers(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> topPerformers = statisticsService.getTopPerformers(limit);
            return ResponseEntity.ok(topPerformers);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/club-rankings")
    public ResponseEntity<Map<String, Object>> getClubRankings() {
        try {
            Map<String, Object> clubRankings = statisticsService.getClubRankings();
            return ResponseEntity.ok(clubRankings);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/event-analysis")
    public ResponseEntity<Map<String, Object>> getEventAnalysis() {
        try {
            Map<String, Object> eventAnalysis = statisticsService.getEventAnalysis();
            return ResponseEntity.ok(eventAnalysis);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/performance-trends")
    public ResponseEntity<Map<String, Object>> getPerformanceTrends() {
        try {
            Map<String, Object> trends = statisticsService.getPerformanceTrends();
            return ResponseEntity.ok(trends);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/age-group-analysis")
    public ResponseEntity<Map<String, Object>> getAgeGroupAnalysis() {
        try {
            Map<String, Object> ageAnalysis = statisticsService.getAgeGroupAnalysis();
            return ResponseEntity.ok(ageAnalysis);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }




}

