package com.example.missionentreprise.controllers;

import com.example.missionentreprise.Services.ScraperService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scraper/news")
public class NewScraperController {

    private final ScraperService scraperService;

    @Autowired
    public NewScraperController(ScraperService scraperService) {
        this.scraperService = scraperService;
    }

    @GetMapping()
    public ResponseEntity<List<ScraperService.NewsItem>> scrapeWebsite(@RequestParam String url) {
        List<ScraperService.NewsItem> newsItems = scraperService.scrapeNews(url);
        return ResponseEntity.ok(newsItems);
    }


}
