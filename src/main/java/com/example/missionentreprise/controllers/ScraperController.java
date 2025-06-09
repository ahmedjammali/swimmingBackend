package com.example.missionentreprise.controllers;

import com.example.missionentreprise.entities.AthleteResult;
import com.example.missionentreprise.repositories.AthleteResultRepository;
import com.example.missionentreprise.repositories.CompetitionEventRepository;
import com.example.missionentreprise.Services.ScraperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;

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
                for (ScraperService.CompetitionEvent event : link.getCompetitionData()) {
                    Map<String, String> bestResult = event.getBestResult();
                    if (bestResult != null) {
                        bestResults.put(event.getTitle(), bestResult);
                    }
                }
            }
        }

        return bestResults;
    }


    @PostMapping("/save-all")
    public ResponseEntity<String> scrapeAndSaveAllData() throws IOException {
        List<ScraperService.ResultGroup> groups = scraperService.scrapeResults();

        for (ScraperService.ResultGroup group : groups) {
            for (ScraperService.ResultLink link : group.getLinks()) {
                List<ScraperService.CompetitionEvent> competitionEvents = scraperService.scrapeCompetitionData(link.getUrl());
                scraperService.saveScrapedCompetition(competitionEvents);
            }
        }

        return ResponseEntity.ok("All scraped data saved successfully!");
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
                        stats.put("medals", 0);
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

                    // Count medals (top 3 places)
                    String place = result.getPlace();
                    if (place != null && (place.equals("1") || place.equals("2") || place.equals("3"))) {
                        stats.put("medals", (int)stats.get("medals") + 1);
                    }
                }
            }

            // Convert to list and sort by points
            List<Map<String, Object>> clubPerformance = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> entry : clubStats.entrySet()) {
                Map<String, Object> clubData = new HashMap<>(entry.getValue());
                clubData.put("club", entry.getKey());
                clubPerformance.add(clubData);
            }

            // Sort by points (descending)
            clubPerformance.sort((a, b) ->
                    Double.compare((double)b.get("points"), (double)a.get("points")));

            return ResponseEntity.ok(clubPerformance);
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

            // Define age groups
            Map<String, Integer> ageGroups = new HashMap<>();
            ageGroups.put("10-12", 0);
            ageGroups.put("13-14", 0);
            ageGroups.put("15-16", 0);
            ageGroups.put("17-18", 0);
            ageGroups.put("19+", 0);

            int currentYear = Calendar.getInstance().get(Calendar.YEAR);

            // Count swimmers in each age group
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

                        ageGroups.put(ageGroup, ageGroups.get(ageGroup) + 1);
                    } catch (NumberFormatException e) {
                        // Skip invalid birth years
                    }
                }
            }

            // Convert to list format
            List<Map<String, Object>> ageDistribution = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : ageGroups.entrySet()) {
                Map<String, Object> ageData = new HashMap<>();
                ageData.put("group", entry.getKey());
                ageData.put("count", entry.getValue());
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

            // Count events by type
            Map<String, Integer> eventCounts = new HashMap<>();

            for (com.example.missionentreprise.entities.CompetitionEvent event : events) {
                String title = event.getTitle();
                String eventType = extractEventType(title);

                eventCounts.put(eventType, eventCounts.getOrDefault(eventType, 0) + 1);
            }

            // Convert to list and sort by count
            List<Map<String, Object>> eventPopularity = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : eventCounts.entrySet()) {
                Map<String, Object> eventData = new HashMap<>();
                eventData.put("event", entry.getKey());
                eventData.put("count", entry.getValue());
                eventPopularity.add(eventData);
            }

            // Sort by count (descending)
            eventPopularity.sort((a, b) ->
                    Integer.compare((int)b.get("count"), (int)a.get("count")));

            return ResponseEntity.ok(eventPopularity);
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
