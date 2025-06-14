package com.example.missionentreprise.Services;


import com.example.missionentreprise.entities.AthleteResult;
import com.example.missionentreprise.entities.CompetitionEvent;
import com.example.missionentreprise.entities.Medal;
import com.example.missionentreprise.repositories.CompetitionEventRepository;
import com.example.missionentreprise.repositories.MedalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Autowired
    private CompetitionEventRepository competitionEventRepository;

    @Autowired
    private MedalRepository medalRepository;

    public Map<String, Object> getOverallStatistics() {
        Map<String, Object> stats = new HashMap<>();

        List<CompetitionEvent> events = competitionEventRepository.findAll();
        List<Medal> medals = medalRepository.findAll();

        // Basic counts
        stats.put("totalEvents", events.size());
        stats.put("totalMedals", medals.size());
        stats.put("totalGoldMedals", medalRepository.countByType(Medal.MedalType.GOLD));
        stats.put("totalSilverMedals", medalRepository.countByType(Medal.MedalType.SILVER));
        stats.put("totalBronzeMedals", medalRepository.countByType(Medal.MedalType.BRONZE));

        // Count total participants
        Set<String> uniqueAthletes = new HashSet<>();
        Set<String> uniqueClubs = new HashSet<>();
        Set<String> uniqueNations = new HashSet<>();

        for (CompetitionEvent event : events) {
            for (AthleteResult result : event.getResults()) {
                if (result.getFullName() != null) uniqueAthletes.add(result.getFullName());
                if (result.getClub() != null) uniqueClubs.add(result.getClub());
                if (result.getNation() != null) uniqueNations.add(result.getNation());
            }
        }

        stats.put("totalAthletes", uniqueAthletes.size());
        stats.put("totalClubs", uniqueClubs.size());
        stats.put("totalNations", uniqueNations.size());

        return stats;
    }

    public List<Map<String, Object>> getTopPerformers(int limit) {
        List<CompetitionEvent> events = competitionEventRepository.findAll();
        Map<String, Map<String, Object>> athleteStats = new HashMap<>();

        for (CompetitionEvent event : events) {
            for (AthleteResult result : event.getResults()) {
                String athleteName = result.getFullName();
                if (athleteName == null || athleteName.isEmpty()) continue;

                if (!athleteStats.containsKey(athleteName)) {
                    Map<String, Object> stats = new HashMap<>();
                    stats.put("fullName", athleteName);
                    stats.put("club", result.getClub());
                    stats.put("nation", result.getNation());
                    stats.put("goldMedals", 0);
                    stats.put("silverMedals", 0);
                    stats.put("bronzeMedals", 0);
                    stats.put("totalMedals", 0);
                    stats.put("totalEvents", 0);
                    stats.put("medalScore", 0); // Gold=3, Silver=2, Bronze=1
                    athleteStats.put(athleteName, stats);
                }

                Map<String, Object> stats = athleteStats.get(athleteName);
                stats.put("totalEvents", (int)stats.get("totalEvents") + 1);

                if (result.getMedal() != null) {
                    switch (result.getMedal().getType()) {
                        case GOLD:
                            stats.put("goldMedals", (int)stats.get("goldMedals") + 1);
                            stats.put("medalScore", (int)stats.get("medalScore") + 3);
                            break;
                        case SILVER:
                            stats.put("silverMedals", (int)stats.get("silverMedals") + 1);
                            stats.put("medalScore", (int)stats.get("medalScore") + 2);
                            break;
                        case BRONZE:
                            stats.put("bronzeMedals", (int)stats.get("bronzeMedals") + 1);
                            stats.put("medalScore", (int)stats.get("medalScore") + 1);
                            break;
                    }
                    stats.put("totalMedals", (int)stats.get("totalMedals") + 1);
                }
            }
        }

        return athleteStats.values().stream()
                .sorted((a, b) -> {
                    int scoreA = (int)a.get("medalScore");
                    int scoreB = (int)b.get("medalScore");
                    if (scoreA != scoreB) {
                        return Integer.compare(scoreB, scoreA);
                    }
                    int goldA = (int)a.get("goldMedals");
                    int goldB = (int)b.get("goldMedals");
                    return Integer.compare(goldB, goldA);
                })
                .limit(limit)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getClubRankings() {
        List<CompetitionEvent> events = competitionEventRepository.findAll();
        Map<String, Map<String, Object>> clubStats = new HashMap<>();

        for (CompetitionEvent event : events) {
            for (AthleteResult result : event.getResults()) {
                String club = result.getClub();
                if (club == null || club.isEmpty()) continue;

                if (!clubStats.containsKey(club)) {
                    Map<String, Object> stats = new HashMap<>();
                    stats.put("club", club);
                    stats.put("athletes", new HashSet<String>());
                    stats.put("goldMedals", 0);
                    stats.put("silverMedals", 0);
                    stats.put("bronzeMedals", 0);
                    stats.put("totalMedals", 0);
                    stats.put("medalScore", 0);
                    stats.put("totalEvents", 0);
                    clubStats.put(club, stats);
                }

                Map<String, Object> stats = clubStats.get(club);
                ((Set<String>)stats.get("athletes")).add(result.getFullName());
                stats.put("totalEvents", (int)stats.get("totalEvents") + 1);

                if (result.getMedal() != null) {
                    switch (result.getMedal().getType()) {
                        case GOLD:
                            stats.put("goldMedals", (int)stats.get("goldMedals") + 1);
                            stats.put("medalScore", (int)stats.get("medalScore") + 3);
                            break;
                        case SILVER:
                            stats.put("silverMedals", (int)stats.get("silverMedals") + 1);
                            stats.put("medalScore", (int)stats.get("medalScore") + 2);
                            break;
                        case BRONZE:
                            stats.put("bronzeMedals", (int)stats.get("bronzeMedals") + 1);
                            stats.put("medalScore", (int)stats.get("medalScore") + 1);
                            break;
                    }
                    stats.put("totalMedals", (int)stats.get("totalMedals") + 1);
                }
            }
        }

        // Convert athlete sets to counts and create final rankings
        List<Map<String, Object>> rankings = new ArrayList<>();
        for (Map<String, Object> stats : clubStats.values()) {
            Map<String, Object> clubData = new HashMap<>(stats);
            clubData.put("totalAthletes", ((Set<String>)stats.get("athletes")).size());
            clubData.remove("athletes"); // Remove the set as it's not needed in response
            rankings.add(clubData);
        }

        rankings.sort((a, b) -> {
            int scoreA = (int)a.get("medalScore");
            int scoreB = (int)b.get("medalScore");
            if (scoreA != scoreB) {
                return Integer.compare(scoreB, scoreA);
            }
            int goldA = (int)a.get("goldMedals");
            int goldB = (int)b.get("goldMedals");
            return Integer.compare(goldB, goldA);
        });

        Map<String, Object> result = new HashMap<>();
        result.put("rankings", rankings);
        result.put("totalClubs", rankings.size());

        return result;
    }

    public Map<String, Object> getEventAnalysis() {
        List<CompetitionEvent> events = competitionEventRepository.findAll();
        Map<String, Map<String, Integer>> eventTypes = new HashMap<>();
        Map<String, Integer> eventsByDistance = new HashMap<>();
        Map<String, Integer> eventsByStroke = new HashMap<>();

        for (CompetitionEvent event : events) {
            String title = event.getTitle();

            // Analyze by event type
            String eventType = extractEventType(title);
            if (!eventTypes.containsKey(eventType)) {
                eventTypes.put(eventType, new HashMap<>());
                eventTypes.get(eventType).put("count", 0);
                eventTypes.get(eventType).put("participants", 0);
            }
            eventTypes.get(eventType).put("count", eventTypes.get(eventType).get("count") + 1);
            eventTypes.get(eventType).put("participants",
                    eventTypes.get(eventType).get("participants") + event.getResults().size());

            // Analyze by distance
            String distance = extractDistance(title);
            if (distance != null) {
                eventsByDistance.put(distance, eventsByDistance.getOrDefault(distance, 0) + 1);
            }

            // Analyze by stroke
            String stroke = extractStroke(title);
            if (stroke != null) {
                eventsByStroke.put(stroke, eventsByStroke.getOrDefault(stroke, 0) + 1);
            }
        }

        Map<String, Object> analysis = new HashMap<>();
        analysis.put("eventTypes", eventTypes);
        analysis.put("eventsByDistance", eventsByDistance);
        analysis.put("eventsByStroke", eventsByStroke);
        analysis.put("totalEvents", events.size());

        return analysis;
    }

    public Map<String, Object> getPerformanceTrends() {
        List<CompetitionEvent> events = competitionEventRepository.findAll();
        Map<String, Map<String, Double>> trends = new HashMap<>();

        for (CompetitionEvent event : events) {
            for (AthleteResult result : event.getResults()) {
                String timeStr = result.getTime();
                if (timeStr == null || timeStr.isEmpty() || timeStr.equals("DQ")) continue;

                try {
                    double time = parseTime(timeStr);
                    String eventType = extractEventType(event.getTitle());

                    if (!trends.containsKey(eventType)) {
                        trends.put(eventType, new HashMap<>());
                        trends.get(eventType).put("bestTime", Double.MAX_VALUE);
                        trends.get(eventType).put("averageTime", 0.0);
                        trends.get(eventType).put("totalTimes", 0.0);
                        trends.get(eventType).put("count", 0.0);
                    }

                    Map<String, Double> eventTrends = trends.get(eventType);
                    if (time < eventTrends.get("bestTime")) {
                        eventTrends.put("bestTime", time);
                    }
                    eventTrends.put("totalTimes", eventTrends.get("totalTimes") + time);
                    eventTrends.put("count", eventTrends.get("count") + 1);
                } catch (Exception e) {
                    // Skip invalid times
                }
            }
        }

        // Calculate averages
        for (Map<String, Double> eventTrend : trends.values()) {
            if (eventTrend.get("count") > 0) {
                double average = eventTrend.get("totalTimes") / eventTrend.get("count");
                eventTrend.put("averageTime", average);
            }
            eventTrend.remove("totalTimes"); // Remove intermediate calculation
        }

        Map<String, Object> performanceTrends = new HashMap<>();
        performanceTrends.put("trends", trends);
        return performanceTrends;
    }

    public Map<String, Object> getAgeGroupAnalysis() {
        List<CompetitionEvent> events = competitionEventRepository.findAll();
        Map<String, Map<String, Object>> ageGroups = new HashMap<>();

        String[] groups = {"10-12", "13-14", "15-16", "17-18", "19-21", "22+"};
        for (String group : groups) {
            Map<String, Object> groupData = new HashMap<>();
            groupData.put("participants", new HashSet<String>());
            groupData.put("goldMedals", 0);
            groupData.put("silverMedals", 0);
            groupData.put("bronzeMedals", 0);
            groupData.put("totalMedals", 0);
            groupData.put("totalEvents", 0);
            ageGroups.put(group, groupData);
        }

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        for (CompetitionEvent event : events) {
            for (AthleteResult result : event.getResults()) {
                String birthYearStr = result.getBirthYear();
                if (birthYearStr == null || birthYearStr.isEmpty()) continue;

                try {
                    int birthYear = Integer.parseInt(birthYearStr);
                    int age = currentYear - birthYear;

                    String ageGroup;
                    if (age <= 12) ageGroup = "10-12";
                    else if (age <= 14) ageGroup = "13-14";
                    else if (age <= 16) ageGroup = "15-16";
                    else if (age <= 18) ageGroup = "17-18";
                    else if (age <= 21) ageGroup = "19-21";
                    else ageGroup = "22+";

                    Map<String, Object> groupData = ageGroups.get(ageGroup);
                    ((Set<String>)groupData.get("participants")).add(result.getFullName());
                    groupData.put("totalEvents", (int)groupData.get("totalEvents") + 1);

                    if (result.getMedal() != null) {
                        switch (result.getMedal().getType()) {
                            case GOLD:
                                groupData.put("goldMedals", (int)groupData.get("goldMedals") + 1);
                                break;
                            case SILVER:
                                groupData.put("silverMedals", (int)groupData.get("silverMedals") + 1);
                                break;
                            case BRONZE:
                                groupData.put("bronzeMedals", (int)groupData.get("bronzeMedals") + 1);
                                break;
                        }
                        groupData.put("totalMedals", (int)groupData.get("totalMedals") + 1);
                    }
                } catch (NumberFormatException e) {
                    // Skip invalid birth years
                }
            }
        }

        // Convert participant sets to counts
        Map<String, Object> ageGroupAnalysis = new HashMap<>();
        for (Map.Entry<String, Map<String, Object>> entry : ageGroups.entrySet()) {
            Map<String, Object> groupData = new HashMap<>(entry.getValue());
            groupData.put("participantCount", ((Set<String>)groupData.get("participants")).size());
            groupData.remove("participants");
            ageGroupAnalysis.put(entry.getKey(), groupData);
        }

        return ageGroupAnalysis;
    }

    // Helper methods
    private String extractEventType(String title) {
        String[] parts = title.split(" ");
        if (parts.length < 2) return title;

        String[] remainingParts = Arrays.copyOfRange(parts, 1, parts.length);
        List<String> eventTypeParts = new ArrayList<>();

        for (String part : remainingParts) {
            if (part.equals("Dames") || part.equals("Messieurs") || part.equals("Mixte")) {
                break;
            }
            eventTypeParts.add(part);
        }

        return String.join(" ", eventTypeParts);
    }

    private String extractDistance(String title) {
        String[] parts = title.split(" ");
        if (parts.length > 0) {
            String firstPart = parts[0];
            if (firstPart.matches("\\d+")) {
                return firstPart + "m";
            }
        }
        return null;
    }

    private String extractStroke(String title) {
        String titleLower = title.toLowerCase();
        if (titleLower.contains("libre")) return "Freestyle";
        if (titleLower.contains("dos")) return "Backstroke";
        if (titleLower.contains("brasse")) return "Breaststroke";
        if (titleLower.contains("papillon")) return "Butterfly";
        if (titleLower.contains("4 nages")) return "Individual Medley";
        if (titleLower.contains("relais")) return "Relay";
        return "Other";
    }

    private double parseTime(String timeStr) {
        if (timeStr.contains(":")) {
            String[] parts = timeStr.split(":");
            return Double.parseDouble(parts[0]) * 60 + Double.parseDouble(parts[1]);
        } else {
            return Double.parseDouble(timeStr);
        }
    }

}

