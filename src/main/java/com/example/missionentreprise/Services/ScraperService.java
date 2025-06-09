package com.example.missionentreprise.Services;


import com.example.missionentreprise.entities.AthleteResult;
import com.example.missionentreprise.entities.CompetitionEvent;
import com.example.missionentreprise.entities.Medal;
import com.example.missionentreprise.repositories.CompetitionEventRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.*;

@Service
@Slf4j
public class ScraperService {

    @Autowired
    private CompetitionEventRepository competitionEventRepository;

    // Main method to scrape all results from the main page
    public List<ResultGroup> scrapeResults() throws IOException {
        List<ResultGroup> groupedResults = new ArrayList<>();
        String url = "http://ftnatation.tn/natation-resultats/";

        try {
            Document doc = Jsoup.connect(url)
                    .timeout(15000) // 15 second timeout
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .get();

            Elements elements = doc.select("div.entry-content > *");

            ResultGroup currentGroup = null;

            for (Element el : elements) {
                String tag = el.tagName();

                if (tag.equals("h3") || tag.equals("h4") || tag.equals("p")) {
                    if (el.select("a").isEmpty()) {
                        String title = el.text().trim();
                        if (!title.isEmpty()) {
                            currentGroup = new ResultGroup(title);
                            groupedResults.add(currentGroup);
                            log.info("Found competition group: {}", title);
                        }
                    } else if (currentGroup != null) {
                        // Collect all links from this element first
                        List<ResultLink> tempLinks = new ArrayList<>();

                        for (Element link : el.select("a")) {
                            String text = link.text().trim();

                            // Skip if the link text starts with "//"
                            if (text.startsWith("//")) {
                                continue;
                            }

                            String linkHref = link.absUrl("href");
                            if (!text.isEmpty() && !linkHref.isEmpty()) {
                                ResultLink resultLink = new ResultLink(text, linkHref);
                                tempLinks.add(resultLink);
                            }
                        }

                        // Process and merge consecutive links with same URL
                        for (int i = 0; i < tempLinks.size(); i++) {
                            ResultLink currentLink = tempLinks.get(i);
                            StringBuilder concatenatedText = new StringBuilder(currentLink.getText());

                            // Check consecutive links with same URL
                            int j = i + 1;
                            while (j < tempLinks.size() &&
                                    tempLinks.get(j).getUrl().equals(currentLink.getUrl())) {
                                concatenatedText.append(" - ").append(tempLinks.get(j).getText());
                                j++;
                            }

                            // Create merged link
                            ResultLink mergedLink = new ResultLink(concatenatedText.toString(), currentLink.getUrl());
                            currentGroup.getLinks().add(mergedLink);

                            // Skip the processed links
                            i = j - 1;
                        }
                    }
                }
            }
        } catch (IOException e) {
            log.error("Error scraping main results page: {}", e.getMessage());
            throw e;
        }

        log.info("Found {} competition groups with total {} links",
                groupedResults.size(),
                groupedResults.stream().mapToInt(g -> g.getLinks().size()).sum());

        return groupedResults;
    }

    // Scrape all competition data for each link in the groups
    public void scrapeAllCompetitionData(List<ResultGroup> groups) {
        for (ResultGroup group : groups) {
            for (ResultLink link : group.getLinks()) {
                try {
                    // Check if URL is a PDF before attempting to scrape
                    if (isPdfUrl(link.getUrl())) {
                        log.info("Skipping PDF file: {}", link.getUrl());
                        continue;
                    }

                    List<CompetitionEvent> events = scrapeCompetitionData(link.getUrl());
                    link.setCompetitionData(events);
                    log.info("Successfully scraped {} events from: {}", events.size(), link.getUrl());
                } catch (Exception e) {
                    log.error("Error scraping data from: {} - {}", link.getUrl(), e.getMessage());
                }
            }
        }
    }

    // Check if URL points to a PDF file
    private boolean isPdfUrl(String url) {
        try {
            // First check the URL extension
            if (url.toLowerCase().endsWith(".pdf")) {
                return true;
            }

            // Check the content type via HEAD request
            Connection.Response response = Jsoup.connect(url)
                    .method(Connection.Method.HEAD)
                    .timeout(10000)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .execute();

            String contentType = response.contentType();
            return contentType != null && contentType.toLowerCase().contains("pdf");
        } catch (IOException e) {
            log.warn("Could not determine content type for URL: {} - {}", url, e.getMessage());
            return false;
        }
    }

    // Scrape competition data from a single URL
    public List<CompetitionEvent> scrapeCompetitionData(String url) throws IOException {
        List<CompetitionEvent> events = new ArrayList<>();

        try {
            // Check if it's a PDF before connecting
            if (isPdfUrl(url)) {
                log.info("Skipping PDF file: {}", url);
                return events;
            }

            Document doc = Jsoup.connect(url)
                    .timeout(15000) // 15 second timeout
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .ignoreContentType(false) // Only accept HTML content
                    .get();

            // Find all event titles (red font)
            Elements eventTitles = doc.select("font[color=#FF0000], font[color=\"#FF0000\"]");

            for (Element titleElement : eventTitles) {
                String eventTitle = titleElement.text().trim();
                if (!eventTitle.isEmpty() && !eventTitle.equals("Programme de la Compétition")) {
                    CompetitionEvent currentEvent = new CompetitionEvent(eventTitle);
                    events.add(currentEvent);

                    // Find the next siblings that might contain series and tables
                    Element nextSibling = titleElement.parent().nextElementSibling();
                    String currentSeries = null;

                    while (nextSibling != null) {
                        // Check for series title (blue font)
                        Elements blueFonts = nextSibling.select("font[color=#0000C0], font[color=\"#0000C0\"]");
                        if (!blueFonts.isEmpty()) {
                            currentSeries = blueFonts.first().text().trim();
                            if (!currentSeries.isEmpty()) {
                                currentEvent.getSeries().add(currentSeries);
                            }
                        }

                        // Check for tables (either directly in the element or inside a p tag)
                        Elements tables = nextSibling.select("table");
                        if (!tables.isEmpty() && currentSeries != null) {
                            for (Element table : tables) {
                                processResultsTable(table, currentEvent, currentSeries);
                            }
                        }

                        // Stop if we encounter another event title
                        if (nextSibling.select("font[color=#FF0000]").size() > 0) {
                            break;
                        }

                        nextSibling = nextSibling.nextElementSibling();
                    }
                }
            }
        } catch (org.jsoup.UnsupportedMimeTypeException e) {
            log.warn("Unsupported content type for URL: {} - Skipping", url);
            // Return empty list for unsupported content types
        } catch (IOException e) {
            log.error("IO Exception for URL: {} - {}", url, e.getMessage());
            throw e;
        }

        return events;
    }

    // Process a results table and add it to the event
    private void processResultsTable(Element table, CompetitionEvent event, String series) {
        try {
            Elements headerCells = table.select("tr:first-child td");
            List<String> headers = new ArrayList<>();

            for (Element cell : headerCells) {
                headers.add(cell.text().trim().replaceAll("\\s+", " "));
            }

            Elements dataRows = table.select("tr:gt(0)");
            List<Map<String, String>> results = new ArrayList<>();

            for (Element row : dataRows) {
                Elements cells = row.select("td");
                if (cells.size() >= headers.size()) {
                    Map<String, String> rowData = new LinkedHashMap<>();

                    for (int i = 0; i < headers.size(); i++) {
                        String cellText = cells.get(i).text().trim().replaceAll("\\s+", " ");
                        if (cellText.equals("Frf n.d.")) {
                            cellText = "DQ"; // Disqualified
                        }
                        rowData.put(headers.get(i), cellText);
                    }

                    results.add(rowData);
                }
            }

            if (!results.isEmpty()) {
                event.addResults(series, results);
                log.debug("Processed {} results for event '{}', series '{}'",
                        results.size(), event.getTitle(), series);
            }
        } catch (Exception e) {
            log.error("Error processing results table for event '{}', series '{}': {}",
                    event.getTitle(), series, e.getMessage());
        }
    }

    // Assign medals based on place (1st = Gold, 2nd = Silver, 3rd = Bronze)
    private Medal.MedalType determineMedalType(String place) {
        if (place == null || place.isEmpty()) {
            return null;
        }

        // Remove any non-numeric characters (like dots)
        String cleanPlace = place.replaceAll("[^0-9]", "");

        try {
            int placeNumber = Integer.parseInt(cleanPlace);
            switch (placeNumber) {
                case 1:
                    return Medal.MedalType.GOLD;
                case 2:
                    return Medal.MedalType.SILVER;
                case 3:
                    return Medal.MedalType.BRONZE;
                default:
                    return null;
            }
        } catch (NumberFormatException e) {
            log.debug("Could not parse place '{}' for medal determination", place);
            return null;
        }
    }

    @Transactional
    public void saveScrapedCompetition(List<ScraperService.CompetitionEvent> competitionEvents) {
        for (ScraperService.CompetitionEvent event : competitionEvents) {
            try {
                com.example.missionentreprise.entities.CompetitionEvent entity = new com.example.missionentreprise.entities.CompetitionEvent();
                entity.setTitle(event.getTitle());
                entity.setSeries(event.getSeries());

                List<AthleteResult> athleteResults = new ArrayList<>();

                for (Map.Entry<String, List<Map<String, String>>> entry : event.getResults().entrySet()) {
                    String seriesName = entry.getKey();
                    List<Map<String, String>> results = entry.getValue();

                    for (Map<String, String> resultData : results) {
                        try {
                            AthleteResult athleteResult = new AthleteResult();
                            athleteResult.setSeriesName(seriesName);
                            athleteResult.setPlace(resultData.get("Place"));
                            athleteResult.setFullName(resultData.get("Nom et prénom"));
                            athleteResult.setNation(resultData.get("Nation"));
                            athleteResult.setBirthYear(resultData.get("Naissance"));
                            athleteResult.setClub(resultData.get("Club"));
                            athleteResult.setTime(resultData.get("Temps"));
                            athleteResult.setPoints(resultData.get("Points"));

                            var tempsDePassage = resultData.get("Temps de passage");
                            if (tempsDePassage != null && !tempsDePassage.isEmpty()) {
                                tempsDePassage = tempsDePassage.substring(0, Math.min(20, tempsDePassage.length()));
                            }
                            athleteResult.setSplitTime(tempsDePassage);

                            athleteResult.setCompetitionEvent(entity);

                            // Create medal if athlete placed in top 3
                            Medal.MedalType medalType = determineMedalType(athleteResult.getPlace());
                            if (medalType != null) {
                                Medal medal = new Medal();
                                medal.setType(medalType);
                                medal.setEventTitle(event.getTitle());
                                medal.setAthleteResult(athleteResult);
                                athleteResult.setMedal(medal);

                                log.debug("Assigned {} medal to {} for event '{}'",
                                        medalType, athleteResult.getFullName(), event.getTitle());
                            }

                            athleteResults.add(athleteResult);
                        } catch (Exception e) {
                            log.error("Error processing athlete result in event '{}': {}",
                                    event.getTitle(), e.getMessage());
                        }
                    }
                }

                entity.setResults(athleteResults);
                competitionEventRepository.save(entity);

                log.info("Saved competition event '{}' with {} results",
                        entity.getTitle(), athleteResults.size());

            } catch (Exception e) {
                log.error("Error saving competition event '{}': {}", event.getTitle(), e.getMessage());
                throw e; // Re-throw to trigger transaction rollback
            }
        }
    }

    // ====== Data Model Classes ======

    public static class ResultGroup {
        private String title;
        private List<ResultLink> links = new ArrayList<>();

        public ResultGroup(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }

        public List<ResultLink> getLinks() {
            return links;
        }
    }

    public static class ResultLink {
        private String text;
        private String url;
        private List<CompetitionEvent> competitionData;

        public ResultLink(String text, String url) {
            this.text = text;
            this.url = url;
        }

        public String getText() {
            return text;
        }

        public String getUrl() {
            return url;
        }

        public List<CompetitionEvent> getCompetitionData() {
            return competitionData;
        }

        public void setCompetitionData(List<CompetitionEvent> competitionData) {
            this.competitionData = competitionData;
        }
    }

    public static class CompetitionEvent {
        private String title;
        private List<String> series = new ArrayList<>();
        private Map<String, List<Map<String, String>>> results = new HashMap<>();

        public CompetitionEvent(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }

        public List<String> getSeries() {
            return series;
        }

        public Map<String, List<Map<String, String>>> getResults() {
            return results;
        }

        public void addResults(String seriesName, List<Map<String, String>> seriesResults) {
            results.put(seriesName, seriesResults);
        }

        // Get results for a specific series
        public List<Map<String, String>> getResultsForSeries(String seriesName) {
            return results.getOrDefault(seriesName, new ArrayList<>());
        }

        // Get all participants across all series
        public List<String> getAllParticipants() {
            Set<String> participants = new HashSet<>();

            for (List<Map<String, String>> seriesResults : results.values()) {
                for (Map<String, String> result : seriesResults) {
                    String name = result.get("Nom et prénom");
                    if (name != null && !name.isEmpty()) {
                        participants.add(name);
                    }
                }
            }

            return new ArrayList<>(participants);
        }

        // Get the best time for an event across all series
        public Map<String, String> getBestResult() {
            Map<String, String> bestResult = null;
            double bestTime = Double.MAX_VALUE;

            for (List<Map<String, String>> seriesResults : results.values()) {
                for (Map<String, String> result : seriesResults) {
                    String timeStr = result.get("Temps");
                    if (timeStr != null && !timeStr.isEmpty() && !timeStr.equals("DQ")) {
                        try {
                            double time = parseTime(timeStr);
                            if (time < bestTime) {
                                bestTime = time;
                                bestResult = result;
                            }
                        } catch (Exception e) {
                            // Skip invalid time formats
                        }
                    }
                }
            }

            return bestResult;
        }

        // Helper method to parse time strings into seconds
        private double parseTime(String timeStr) {
            if (timeStr.contains(":")) {
                String[] parts = timeStr.split(":");
                return Double.parseDouble(parts[0]) * 60 + Double.parseDouble(parts[1]);
            } else {
                return Double.parseDouble(timeStr);
            }
        }
    }


    public List<NewsItem> scrapeNews(String url) {
        List<NewsItem> newsItems = new ArrayList<>();

        try {
            // Connect to the website and get the HTML document
            Document doc = Jsoup.connect(url)
                    .timeout(15000)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .get();

            // Select all items from the grid
            Elements items = doc.select(".grid-items .item");

            for (Element item : items) {
                NewsItem newsItem = new NewsItem();

                // Extract title and link
                Element titleElement = item.selectFirst(".title_link a");
                if (titleElement != null) {
                    newsItem.setTitle(titleElement.text());
                    newsItem.setLink(titleElement.attr("href"));
                }

                // Extract date
                Element dateElement = item.selectFirst(".post_date");
                if (dateElement != null) {
                    newsItem.setDate(dateElement.text().trim());
                }

                // Extract category
                Element categoryElement = item.selectFirst(".categories a");
                if (categoryElement != null) {
                    newsItem.setCategory(categoryElement.text());
                }

                newsItems.add(newsItem);
            }

        } catch (IOException e) {
            log.error("Error scraping news from: {} - {}", url, e.getMessage());
        }

        return newsItems;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NewsItem {
        private String title;
        private String link;
        private String date;
        private String category;
    }
}