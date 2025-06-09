package com.example.missionentreprise.Services;

import com.example.missionentreprise.entities.AthleteResult;
import com.example.missionentreprise.entities.CompetitionEvent;
import com.example.missionentreprise.repositories.CompetitionEventRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

@Service
public class ScraperService {

    @Autowired
    private CompetitionEventRepository competitionEventRepository;

    // Main method to scrape all results from the main page
    public List<ResultGroup> scrapeResults() throws IOException {
        List<ResultGroup> groupedResults = new ArrayList<>();
        String url = "http://ftnatation.tn/natation-resultats/";
        Document doc = Jsoup.connect(url).get();
        Elements elements = doc.select("div.entry-content > *");

        ResultGroup currentGroup = null;

        for (Element el : elements) {
            String tag = el.tagName();

            if (tag.equals("h3") || tag.equals("h4") || tag.equals("p")) {
                if (el.select("a").isEmpty()) {
                    // If this is a title with no links, start new group
                    String title = el.text().trim();
                    if (!title.isEmpty()) {
                        currentGroup = new ResultGroup(title);
                        groupedResults.add(currentGroup);
                    }
                } else if (currentGroup != null) {
                    // If it contains links, add them to the current group
                    for (Element link : el.select("a")) {
                        String text = link.text().trim();
                        String linkHref = link.absUrl("href");
                        if (!text.isEmpty() && !linkHref.isEmpty()) {
                            ResultLink resultLink = new ResultLink(text, linkHref);
                            currentGroup.getLinks().add(resultLink);
                        }
                    }
                }
            }
        }

        return groupedResults;
    }

    // Scrape all competition data for each link in the groups
    public void scrapeAllCompetitionData(List<ResultGroup> groups) {
        for (ResultGroup group : groups) {
            for (ResultLink link : group.getLinks()) {
                try {
                    List<CompetitionEvent> events = scrapeCompetitionData(link.getUrl());
                    link.setCompetitionData(events);
                } catch (IOException e) {
                    System.err.println("Error scraping data from: " + link.getUrl());
                    e.printStackTrace();
                }
            }
        }
    }

    // Scrape competition data from a single URL
    public List<CompetitionEvent> scrapeCompetitionData(String url) throws IOException {
        List<CompetitionEvent> events = new ArrayList<>();
        Document doc = Jsoup.connect(url).get();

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

        return events;
    }

    // Process a results table and add it to the event
    private void processResultsTable(Element table, CompetitionEvent event, String series) {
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
            Document doc = Jsoup.connect(url).get();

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
            e.printStackTrace();
        }

        return newsItems;
    }
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public class NewsItem {
        private String title;
        private String link;
        private String date;
        private String category;
    }



    public void saveScrapedCompetition(List<ScraperService.CompetitionEvent> competitionEvents) {
        for (ScraperService.CompetitionEvent event : competitionEvents) {
            com.example.missionentreprise.entities.CompetitionEvent entity = new com.example.missionentreprise.entities.CompetitionEvent();
            entity.setTitle(event.getTitle());
            entity.setSeries(event.getSeries());

            List<AthleteResult> athleteResults = new ArrayList<>();
            for (Map.Entry<String, List<Map<String, String>>> entry : event.getResults().entrySet()) {
                String seriesName = entry.getKey();
                List<Map<String, String>> results = entry.getValue();
                for (Map<String, String> resultData : results) {
                    AthleteResult athleteResult = new AthleteResult();
                    athleteResult.setSeriesName(seriesName);
                    athleteResult.setPlace(resultData.get("Place"));
                    athleteResult.setFullName(resultData.get("Nom et prénom"));
                    athleteResult.setNation(resultData.get("Nation"));
                    athleteResult.setBirthYear(resultData.get("Naissance"));
                    athleteResult.setClub(resultData.get("Club"));
                    athleteResult.setTime(resultData.get("Temps"));
                    athleteResult.setPoints(resultData.get("Points"));
                    var Temps_de_passage  = resultData.get("Temps de passage");
                    if (Temps_de_passage !=null && !Temps_de_passage.isEmpty()){
                        Temps_de_passage = Temps_de_passage.substring(0, Math.min(20, Temps_de_passage.length())) ;
                        athleteResult.setSplitTime(Temps_de_passage);
                    }else {
                        athleteResult.setSplitTime(Temps_de_passage);
                    }

                    athleteResult.setSplitTime(Temps_de_passage);
                    athleteResult.setCompetitionEvent(entity); // set the relationship
                    athleteResults.add(athleteResult);
                }
            }
            entity.setResults(athleteResults);
            competitionEventRepository.save(entity); // saves both event and athletes
        }
    }




}
