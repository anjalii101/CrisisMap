package com.example.crisismap.controller;

import com.example.crisismap.model.ProcessedTweet;
import com.example.crisismap.repo.ProcessedTweetRepository;
import com.example.crisismap.scheduler.TwitterIngestScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/map")
public class MapController {
    private final ProcessedTweetRepository repo;
    private final TwitterIngestScheduler scheduler;
    private final Logger log = LoggerFactory.getLogger(MapController.class);

    public MapController(ProcessedTweetRepository repo, TwitterIngestScheduler scheduler) {
        this.repo = repo;
        this.scheduler = scheduler;
    }

    /**
     * Example:
     * GET /api/map/tweets?south=12.9&north=13.1&west=77.5&east=77.7&limit=50
     */
    @GetMapping("/tweets")
    public ResponseEntity<List<ProcessedTweet>> getTweets(
            @RequestParam(required = false) Double south,
            @RequestParam(required = false) Double north,
            @RequestParam(required = false) Double west,
            @RequestParam(required = false) Double east,
            @RequestParam(defaultValue = "50") int limit) {

        // If caller didn't supply bounding box, return bad request (you can change this behavior)
        if (south == null || north == null || west == null || east == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }

        // Prefer repository-level limiting — if not available, apply in-memory limit
        List<ProcessedTweet> list = repo.findInBoundingBox(south, north, west, east);
        if (list == null || list.isEmpty()) {
            return ResponseEntity.ok(List.of()); // empty array with 200
        }

        if (list.size() > limit) {
            return ResponseEntity.ok(list.subList(0, Math.max(0, limit)));
        }
        return ResponseEntity.ok(list);
    }

    @GetMapping("/tweet/{id}")
    public ResponseEntity<ProcessedTweet> getTweet(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));
    }

    // TEMPORARY: call once to force immediate ingestion & processing of mock tweets
    @PostMapping("/debug/seed")
    public ResponseEntity<String> seedNow() {
        try {
            scheduler.poll(); // call the scheduler method directly
            return ResponseEntity.ok("seeded");
        } catch (Exception e) {
            log.error("Error during seed/poll", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("seed failed: " + e.getMessage());
        }
    }
}
