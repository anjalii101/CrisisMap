package com.example.crisismap.service;

import com.example.crisismap.client.MockMlClient;
import com.example.crisismap.model.ProcessedTweet;
import com.example.crisismap.model.Tweet;
import com.example.crisismap.repo.ProcessedTweetRepository;
import com.example.crisismap.repo.TweetRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ProcessingService {
    private static final Logger log = LoggerFactory.getLogger(ProcessingService.class);

    private final MockMlClient mlClient;
    private final GeocodingService geocodingService;
    private final ProcessedTweetRepository processedRepo;
    private final TweetRepository tweetRepo;
    private final ObjectMapper objectMapper;

    public ProcessingService(MockMlClient mlClient,
                             GeocodingService geocodingService,
                             ProcessedTweetRepository processedRepo,
                             TweetRepository tweetRepo) {
        this.mlClient = mlClient;
        this.geocodingService = geocodingService;
        this.processedRepo = processedRepo;
        this.tweetRepo = tweetRepo;
        this.objectMapper = new ObjectMapper();
    }

    // NOTE: no longer throws JsonProcessingException — JSON errors are handled internally
    public void process(Tweet tweet) {
        if (tweet == null || tweet.getId() == null) {
            log.warn("Skipping null tweet or tweet with null id");
            return;
        }

        // ensure raw tweet saved
        if (!tweetRepo.existsById(tweet.getId())) {
            tweet.setIngestedAt(OffsetDateTime.now());
            try {
                tweetRepo.save(tweet);
                log.debug("Saved raw tweet id={} text={}", tweet.getId(), tweet.getRawText());
            } catch (Exception ex) {
                log.error("Failed to save raw tweet id={}", tweet.getId(), ex);
            }
        } else {
            log.debug("Raw tweet id={} already exists, skipping raw save", tweet.getId());
        }

        // ML prediction (mock)
        Map<String, Object> urg = mlClient.predictUrgency(tweet.getRawText());
        String label = urg == null ? null : (String) urg.get("label");
        double score = 0.0;
        try {
            if (urg != null && urg.get("score") != null) {
                score = ((Number) urg.get("score")).doubleValue();
            }
        } catch (ClassCastException cce) {
            log.warn("Unexpected score type from ML client for tweet id={}: {}", tweet.getId(), urg.get("score"));
        }

        // Location extraction and geocoding (mock)
        String locText = mlClient.extractLocation(tweet.getRawText());
        double[] coords = null;
        try {
            coords = geocodingService.geocode(locText);
        } catch (Exception e) {
            log.warn("Geocoding failed for tweet id={} locText='{}' : {}", tweet.getId(), locText, e.getMessage());
        }

        double severity = computeSeverity(label, score, locText);

        ProcessedTweet p = new ProcessedTweet();
        p.setId(tweet.getId());
        p.setSentiment(label);
        p.setUrgencyConfidence(score);
        p.setSeverityScore(severity);
        p.setLocationText(locText);
        if (coords != null && coords.length >= 2) {
            p.setGeoLat(coords[0]);
            p.setGeoLon(coords[1]);
        }

        // Serialize entities: handle JsonProcessingException locally and fall back to empty array.
        try {
            p.setEntities(objectMapper.writeValueAsString(List.of()));
        } catch (JsonProcessingException jpe) {
            log.error("Failed to serialize entities for tweet id={}. Storing empty array instead.", tweet.getId(), jpe);
            p.setEntities("[]");
        }

        p.setProcessedAt(OffsetDateTime.now());

        try {
            processedRepo.save(p);
            log.info("Processed tweet id={} sentiment={} severity={}", p.getId(), p.getSentiment(), p.getSeverityScore());
        } catch (Exception ex) {
            log.error("Failed to save processed tweet id={}", p.getId(), ex);
        }
    }

    private double computeSeverity(String label, double score, String locText) {
        double multiplier = 0.1;
        if (label != null) {
            if (label.equals("URGENT")) multiplier = 1.0;
            else if (label.equals("MODERATE")) multiplier = 0.6;
        }
        double s = score * multiplier;
        if (locText != null && !locText.isBlank()) s += 0.05;
        return Math.min(1.0, s);
    }

}
