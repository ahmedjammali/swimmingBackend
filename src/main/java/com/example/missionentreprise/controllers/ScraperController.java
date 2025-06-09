package com.example.missionentreprise.controllers;
import com.example.missionentreprise.Services.ScraperService;
import com.example.missionentreprise.entities.AthleteResult;
import com.example.missionentreprise.entities.Medal;
import com.example.missionentreprise.repositories.AthleteResultRepository;
import com.example.missionentreprise.repositories.CompetitionEventRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/scraper")
public class ScraperController {

    @Autowired
    private ScraperService scraperService;
    @Autowired
    private CompetitionEventRepository competitionEventRepository;
    @Autowired
    private AthleteResultRepository athleteResultRepository;

    // 1. Get all competition groups (titles + links)
    @GetMapping
    public List<ScraperService.ResultGroup> getAllCompetitions() throws IOException {
        return scraperService.scrapeResults();
    }

    // 2. Get detailed results for a specific competition (by URL index)
    @GetMapping("/details/{groupIndex}/{linkIndex}")
    public List<ScraperService.CompetitionEvent> getCompetitionDetails(
            @PathVariable int groupIndex,
            @PathVariable int linkIndex
    ) throws IOException {
        List<ScraperService.ResultGroup> groups = scraperService.scrapeResults();
        if (groupIndex >= groups.size()) {
            throw new IllegalArgumentException("Invalid group index");
        }

        ScraperService.ResultGroup group = groups.get(groupIndex);
        if (linkIndex >= group.getLinks().size()) {
            throw new IllegalArgumentException("Invalid link index");
        }

        String url = group.getLinks().get(linkIndex).getUrl();
        return scraperService.scrapeCompetitionData(url);
    }

    // 3. Get best results across all competitions
    @GetMapping("/best-results")
    public Map<String, Map<String, String>> getBestResults() throws IOException {
        List<ScraperService.ResultGroup> groups = scraperService.scrapeResults();
        scraperService.scrapeAllCompetitionData(groups);

        Map<String, Map<String, String>> bestResults = new HashMap<>();

        for (ScraperService.ResultGroup group : groups) {
            for (ScraperService.ResultLink link : group.getLinks()) {
                if (link.getCompetitionData() != null) {
                    for (ScraperService.CompetitionEvent event : link.getCompetitionData()) {
                        Map<String, String> bestResult = event.getBestResult();
                        if (bestResult != null) {
                            bestResults.put(event.getTitle(), bestResult);
                        }
                    }
                }
            }
        }

        return bestResults;
    }

    @PostMapping("/save-all")
    public ResponseEntity<String> scrapeAndSaveAllData() throws IOException {
        List<ScraperService.ResultGroup> groups = scraperService.scrapeResults();
        int successCount = 0;
        int skipCount = 0;
        int errorCount = 0;

        for (ScraperService.ResultGroup group : groups) {
            for (ScraperService.ResultLink link : group.getLinks()) {
                try {
                    List<ScraperService.CompetitionEvent> competitionEvents = scraperService.scrapeCompetitionData(link.getUrl());
                    if (!competitionEvents.isEmpty()) {
                        scraperService.saveScrapedCompetition(competitionEvents);
                        successCount++;
                    } else {
                        skipCount++;
                    }
                } catch (Exception e) {
                    System.err.println("Error processing link: " + link.getUrl() + " - " + e.getMessage());
                    errorCount++;
                }
            }
        }

        String message = String.format("Scraping completed! Success: %d, Skipped: %d, Errors: %d",
                successCount, skipCount, errorCount);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/competitions/all")
    public ResponseEntity<List<Map<String, Object>>> getAllCompetitionResults() {
        try {
            // Get all events from the database
            List<com.example.missionentreprise.entities.CompetitionEvent> events = competitionEventRepository.findAll();
            List<Map<String, Object>> allCompetitionData = new ArrayList<>();

            for (com.example.missionentreprise.entities.CompetitionEvent event : events) {
                Map<String, Object> eventData = new HashMap<>();
                eventData.put("title", event.getTitle());

                // Convert athlete results to the format expected by the frontend
                Map<String, List<Map<String, String>>> seriesResults = new HashMap<>();

                for (AthleteResult result : event.getResults()) {
                    String seriesName = result.getSeriesName();

                    // Create series list if it doesn't exist
                    if (!seriesResults.containsKey(seriesName)) {
                        seriesResults.put(seriesName, new ArrayList<>());
                    }

                    // Convert athlete result to map
                    Map<String, String> resultMap = new HashMap<>();
                    resultMap.put("place", result.getPlace());
                    resultMap.put("full_name", result.getFullName());
                    resultMap.put("nation", result.getNation());
                    resultMap.put("birth_year", result.getBirthYear());
                    resultMap.put("club", result.getClub());
                    resultMap.put("time", result.getTime());
                    resultMap.put("points", result.getPoints());
                    resultMap.put("split_time", result.getSplitTime());

                    // Add medal information
                    if (result.getMedal() != null) {
                        resultMap.put("medal", result.getMedal().getType().toString());
                    } else {
                        resultMap.put("medal", "NONE");
                    }

                    seriesResults.get(seriesName).add(resultMap);
                }

                eventData.put("results", seriesResults);
                allCompetitionData.add(eventData);
            }

            return ResponseEntity.ok(allCompetitionData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/analytics/club-performance")
    public ResponseEntity<List<Map<String, Object>>> getClubPerformance() {
        try {
            // Get all events from the database
            List<com.example.missionentreprise.entities.CompetitionEvent> events = competitionEventRepository.findAll();

            // Calculate club statistics
            Map<String, Map<String, Object>> clubStats = new HashMap<>();

            for (com.example.missionentreprise.entities.CompetitionEvent event : events) {
                for (AthleteResult result : event.getResults()) {
                    String club = result.getClub();
                    if (club == null || club.isEmpty()) continue;

                    if (!clubStats.containsKey(club)) {
                        Map<String, Object> stats = new HashMap<>();
                        stats.put("count", 0);
                        stats.put("points", 0.0);
                        stats.put("goldMedals", 0);
                        stats.put("silverMedals", 0);
                        stats.put("bronzeMedals", 0);
                        stats.put("totalMedals", 0);
                        clubStats.put(club, stats);
                    }

                    Map<String, Object> stats = clubStats.get(club);

                    // Increment participation count
                    stats.put("count", (int)stats.get("count") + 1);

                    // Add points if available
                    String pointsStr = result.getPoints();
                    if (pointsStr != null && !pointsStr.isEmpty()) {
                        try {
                            double points = Double.parseDouble(pointsStr);
                            stats.put("points", (double)stats.get("points") + points);
                        } catch (NumberFormatException e) {
                            // Skip invalid points
                        }
                    }

                    // Count medals
                    if (result.getMedal() != null) {
                        switch (result.getMedal().getType()) {
                            case GOLD:
                                stats.put("goldMedals", (int)stats.get("goldMedals") + 1);
                                break;
                            case SILVER:
                                stats.put("silverMedals", (int)stats.get("silverMedals") + 1);
                                break;
                            case BRONZE:
                                stats.put("bronzeMedals", (int)stats.get("bronzeMedals") + 1);
                                break;
                        }
                        stats.put("totalMedals", (int)stats.get("totalMedals") + 1);
                    }
                }
            }

            // Convert to list and sort by total medals, then by gold medals
            List<Map<String, Object>> clubPerformance = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> entry : clubStats.entrySet()) {
                Map<String, Object> clubData = new HashMap<>(entry.getValue());
                clubData.put("club", entry.getKey());
                clubPerformance.add(clubData);
            }

            // Sort by total medals (descending), then by gold medals (descending)
            clubPerformance.sort((a, b) -> {
                int totalA = (int)a.get("totalMedals");
                int totalB = (int)b.get("totalMedals");
                if (totalA != totalB) {
                    return Integer.compare(totalB, totalA);
                }
                int goldA = (int)a.get("goldMedals");
                int goldB = (int)b.get("goldMedals");
                return Integer.compare(goldB, goldA);
            });

            return ResponseEntity.ok(clubPerformance);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/analytics/medal-summary")
    public ResponseEntity<Map<String, Object>> getMedalSummary() {
        try {
            List<com.example.missionentreprise.entities.CompetitionEvent> events = competitionEventRepository.findAll();

            Map<String, Object> medalSummary = new HashMap<>();
            int totalGold = 0, totalSilver = 0, totalBronze = 0;
            Map<String, Integer> medalsByClub = new HashMap<>();
            Map<String, Integer> medalsByNation = new HashMap<>();

            for (com.example.missionentreprise.entities.CompetitionEvent event : events) {
                for (AthleteResult result : event.getResults()) {
                    if (result.getMedal() != null) {
                        String club = result.getClub();
                        String nation = result.getNation();

                        switch (result.getMedal().getType()) {
                            case GOLD:
                                totalGold++;
                                break;
                            case SILVER:
                                totalSilver++;
                                break;
                            case BRONZE:
                                totalBronze++;
                                break;
                        }

                        // Count medals by club
                        if (club != null && !club.isEmpty()) {
                            medalsByClub.put(club, medalsByClub.getOrDefault(club, 0) + 1);
                        }

                        // Count medals by nation
                        if (nation != null && !nation.isEmpty()) {
                            medalsByNation.put(nation, medalsByNation.getOrDefault(nation, 0) + 1);
                        }
                    }
                }
            }

            medalSummary.put("totalGold", totalGold);
            medalSummary.put("totalSilver", totalSilver);
            medalSummary.put("totalBronze", totalBronze);
            medalSummary.put("totalMedals", totalGold + totalSilver + totalBronze);
            medalSummary.put("medalsByClub", medalsByClub);
            medalSummary.put("medalsByNation", medalsByNation);

            return ResponseEntity.ok(medalSummary);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/analytics/top-athletes")
    public ResponseEntity<List<Map<String, Object>>> getTopAthletes() {
        try {
            List<com.example.missionentreprise.entities.CompetitionEvent> events = competitionEventRepository.findAll();

            // Map to store athlete statistics
            Map<String, Map<String, Object>> athleteStats = new HashMap<>();

            for (com.example.missionentreprise.entities.CompetitionEvent event : events) {
                for (AthleteResult result : event.getResults()) {
                    String athleteName = result.getFullName();
                    if (athleteName == null || athleteName.isEmpty()) continue;

                    if (!athleteStats.containsKey(athleteName)) {
                        Map<String, Object> stats = new HashMap<>();
                        stats.put("fullName", athleteName);
                        stats.put("club", result.getClub());
                        stats.put("nation", result.getNation());
                        stats.put("birthYear", result.getBirthYear());
                        stats.put("goldMedals", 0);
                        stats.put("silverMedals", 0);
                        stats.put("bronzeMedals", 0);
                        stats.put("totalMedals", 0);
                        stats.put("totalEvents", 0);
                        stats.put("totalPoints", 0.0);
                        athleteStats.put(athleteName, stats);
                    }

                    Map<String, Object> stats = athleteStats.get(athleteName);
                    stats.put("totalEvents", (int)stats.get("totalEvents") + 1);

                    // Add points
                    String pointsStr = result.getPoints();
                    if (pointsStr != null && !pointsStr.isEmpty()) {
                        try {
                            double points = Double.parseDouble(pointsStr);
                            stats.put("totalPoints", (double)stats.get("totalPoints") + points);
                        } catch (NumberFormatException e) {
                            // Skip invalid points
                        }
                    }

                    // Count medals
                    if (result.getMedal() != null) {
                        switch (result.getMedal().getType()) {
                            case GOLD:
                                stats.put("goldMedals", (int)stats.get("goldMedals") + 1);
                                break;
                            case SILVER:
                                stats.put("silverMedals", (int)stats.get("silverMedals") + 1);
                                break;
                            case BRONZE:
                                stats.put("bronzeMedals", (int)stats.get("bronzeMedals") + 1);
                                break;
                        }
                        stats.put("totalMedals", (int)stats.get("totalMedals") + 1);
                    }
                }
            }

            // Convert to list and sort by total medals, then by gold medals
            List<Map<String, Object>> topAthletes = new ArrayList<>(athleteStats.values());
            topAthletes.sort((a, b) -> {
                int totalA = (int)a.get("totalMedals");
                int totalB = (int)b.get("totalMedals");
                if (totalA != totalB) {
                    return Integer.compare(totalB, totalA);
                }
                int goldA = (int)a.get("goldMedals");
                int goldB = (int)b.get("goldMedals");
                return Integer.compare(goldB, goldA);
            });

            // Return top 20 athletes
            return ResponseEntity.ok(topAthletes.stream().limit(20).collect(Collectors.toList()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/analytics/age-distribution")
    public ResponseEntity<List<Map<String, Object>>> getAgeDistribution() {
        try {
            // Get all events from the database
            List<com.example.missionentreprise.entities.CompetitionEvent> events = competitionEventRepository.findAll();

            // Define age groups with medal tracking
            Map<String, Map<String, Integer>> ageGroups = new HashMap<>();
            String[] groups = {"10-12", "13-14", "15-16", "17-18", "19+"};
            for (String group : groups) {
                Map<String, Integer> groupData = new HashMap<>();
                groupData.put("count", 0);
                groupData.put("goldMedals", 0);
                groupData.put("silverMedals", 0);
                groupData.put("bronzeMedals", 0);
                ageGroups.put(group, groupData);
            }

            int currentYear = Calendar.getInstance().get(Calendar.YEAR);

            // Count swimmers and medals in each age group
            for (com.example.missionentreprise.entities.CompetitionEvent event : events) {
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
                        else ageGroup = "19+";

                        Map<String, Integer> groupData = ageGroups.get(ageGroup);
                        groupData.put("count", groupData.get("count") + 1);

                        // Count medals
                        if (result.getMedal() != null) {
                            switch (result.getMedal().getType()) {
                                case GOLD:
                                    groupData.put("goldMedals", groupData.get("goldMedals") + 1);
                                    break;
                                case SILVER:
                                    groupData.put("silverMedals", groupData.get("silverMedals") + 1);
                                    break;
                                case BRONZE:
                                    groupData.put("bronzeMedals", groupData.get("bronzeMedals") + 1);
                                    break;
                            }
                        }
                    } catch (NumberFormatException e) {
                        // Skip invalid birth years
                    }
                }
            }

            // Convert to list format
            List<Map<String, Object>> ageDistribution = new ArrayList<>();
            for (Map.Entry<String, Map<String, Integer>> entry : ageGroups.entrySet()) {
                Map<String, Object> ageData = new HashMap<>();
                ageData.put("group", entry.getKey());
                ageData.putAll(entry.getValue());
                ageData.put("totalMedals",
                        entry.getValue().get("goldMedals") +
                                entry.getValue().get("silverMedals") +
                                entry.getValue().get("bronzeMedals"));
                ageDistribution.add(ageData);
            }

            return ResponseEntity.ok(ageDistribution);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/analytics/event-popularity")
    public ResponseEntity<List<Map<String, Object>>> getEventPopularity() {
        try {
            // Get all events from the database
            List<com.example.missionentreprise.entities.CompetitionEvent> events = competitionEventRepository.findAll();

            // Count events by type with medal tracking
            Map<String, Map<String, Integer>> eventCounts = new HashMap<>();

            for (com.example.missionentreprise.entities.CompetitionEvent event : events) {
                String title = event.getTitle();
                String eventType = extractEventType(title);

                if (!eventCounts.containsKey(eventType)) {
                    Map<String, Integer> eventData = new HashMap<>();
                    eventData.put("count", 0);
                    eventData.put("participants", 0);
                    eventData.put("goldMedals", 0);
                    eventData.put("silverMedals", 0);
                    eventData.put("bronzeMedals", 0);
                    eventCounts.put(eventType, eventData);
                }

                Map<String, Integer> eventData = eventCounts.get(eventType);
                eventData.put("count", eventData.get("count") + 1);

                // Count participants and medals
                for (AthleteResult result : event.getResults()) {
                    eventData.put("participants", eventData.get("participants") + 1);

                    if (result.getMedal() != null) {
                        switch (result.getMedal().getType()) {
                            case GOLD:
                                eventData.put("goldMedals", eventData.get("goldMedals") + 1);
                                break;
                            case SILVER:
                                eventData.put("silverMedals", eventData.get("silverMedals") + 1);
                                break;
                            case BRONZE:
                                eventData.put("bronzeMedals", eventData.get("bronzeMedals") + 1);
                                break;
                        }
                    }
                }
            }

            // Convert to list and sort by participant count
            List<Map<String, Object>> eventPopularity = new ArrayList<>();
            for (Map.Entry<String, Map<String, Integer>> entry : eventCounts.entrySet()) {
                Map<String, Object> eventData = new HashMap<>(entry.getValue());
                eventData.put("event", entry.getKey());
                eventData.put("totalMedals",
                        entry.getValue().get("goldMedals") +
                                entry.getValue().get("silverMedals") +
                                entry.getValue().get("bronzeMedals"));
                eventPopularity.add(eventData);
            }

            // Sort by participant count (descending)
            eventPopularity.sort((a, b) ->
                    Integer.compare((int)b.get("participants"), (int)a.get("participants")));

            return ResponseEntity.ok(eventPopularity);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/analytics/nation-performance")
    public ResponseEntity<List<Map<String, Object>>> getNationPerformance() {
        try {
            List<com.example.missionentreprise.entities.CompetitionEvent> events = competitionEventRepository.findAll();

            Map<String, Map<String, Object>> nationStats = new HashMap<>();

            for (com.example.missionentreprise.entities.CompetitionEvent event : events) {
                for (AthleteResult result : event.getResults()) {
                    String nation = result.getNation();
                    if (nation == null || nation.isEmpty()) continue;

                    if (!nationStats.containsKey(nation)) {
                        Map<String, Object> stats = new HashMap<>();
                        stats.put("participants", 0);
                        stats.put("goldMedals", 0);
                        stats.put("silverMedals", 0);
                        stats.put("bronzeMedals", 0);
                        stats.put("totalMedals", 0);
                        stats.put("totalPoints", 0.0);
                        nationStats.put(nation, stats);
                    }

                    Map<String, Object> stats = nationStats.get(nation);
                    stats.put("participants", (int)stats.get("participants") + 1);

                    // Add points
                    String pointsStr = result.getPoints();
                    if (pointsStr != null && !pointsStr.isEmpty()) {
                        try {
                            double points = Double.parseDouble(pointsStr);
                            stats.put("totalPoints", (double)stats.get("totalPoints") + points);
                        } catch (NumberFormatException e) {
                            // Skip invalid points
                        }
                    }

                    // Count medals
                    if (result.getMedal() != null) {
                        switch (result.getMedal().getType()) {
                            case GOLD:
                                stats.put("goldMedals", (int)stats.get("goldMedals") + 1);
                                break;
                            case SILVER:
                                stats.put("silverMedals", (int)stats.get("silverMedals") + 1);
                                break;
                            case BRONZE:
                                stats.put("bronzeMedals", (int)stats.get("bronzeMedals") + 1);
                                break;
                        }
                        stats.put("totalMedals", (int)stats.get("totalMedals") + 1);
                    }
                }
            }

            // Convert to list and sort by total medals
            List<Map<String, Object>> nationPerformance = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> entry : nationStats.entrySet()) {
                Map<String, Object> nationData = new HashMap<>(entry.getValue());
                nationData.put("nation", entry.getKey());
                nationPerformance.add(nationData);
            }

            // Sort by total medals (descending), then by gold medals (descending)
            nationPerformance.sort((a, b) -> {
                int totalA = (int)a.get("totalMedals");
                int totalB = (int)b.get("totalMedals");
                if (totalA != totalB) {
                    return Integer.compare(totalB, totalA);
                }
                int goldA = (int)a.get("goldMedals");
                int goldB = (int)b.get("goldMedals");
                return Integer.compare(goldB, goldA);
            });

            return ResponseEntity.ok(nationPerformance);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // Helper method to extract event type from title
    private String extractEventType(String title) {
        String[] parts = title.split(" ");
        if (parts.length < 2) return title;

        // Remove distance
        String[] remainingParts = Arrays.copyOfRange(parts, 1, parts.length);

        // Find and remove gender
        List<String> eventTypeParts = new ArrayList<>();
        for (String part : remainingParts) {
            if (part.equals("Dames") || part.equals("Messieurs") || part.equals("Mixte")) {
                break;
            }
            eventTypeParts.add(part);
        }

        return String.join(" ", eventTypeParts);
    }

    @GetMapping("/tunisie")
    public ResponseEntity<List<String>> getTunisianClubs() {
        List<String> clubs = athleteResultRepository.findDistinctClubsByNationTun();
        return ResponseEntity.ok(clubs);
    }
}