package com.example.crisismap.scheduler;

import com.example.crisismap.client.MockTwitterClient;
import com.example.crisismap.model.Tweet;
import com.example.crisismap.service.ProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class TwitterIngestScheduler {
    private static final Logger log = LoggerFactory.getLogger(TwitterIngestScheduler.class);
    private final MockTwitterClient twitterClient;
    private final ProcessingService processingService;

    public TwitterIngestScheduler(MockTwitterClient twitterClient, ProcessingService processingService) {
        this.twitterClient = twitterClient;
        this.processingService = processingService;
    }

    @Scheduled(fixedDelayString = "${scheduler.poll-interval-seconds}000")
    public void poll() {
        log.info("Scheduler poll() starting");
        List<Tweet> tweets;
        try {
            tweets = twitterClient.fetchMockTweets();
        } catch (Exception e) {
            log.error("Failed to fetch tweets from MockTwitterClient", e);
            return;
        }

        log.info("Fetched {} mock tweets", tweets == null ? 0 : tweets.size());
        if (tweets == null || tweets.isEmpty()) {
            log.info("No tweets to process");
            return;
        }

        for (Tweet t : tweets) {
            if (t == null || t.getId() == null) {
                log.warn("Skipping null tweet or tweet with null id");
                continue;
            }
            log.info("Processing tweet id={} text={}", t.getId(), t.getRawText());
            try {
                processingService.process(t);
            } catch (Exception ex) {
                // processingService.process shouldn't throw checked JsonProcessingException anymore,
                // but guard against any runtime exception so scheduler continues processing other tweets.
                log.error("Failed to process tweet id={}: {}", t.getId(), ex.getMessage(), ex);
            }
        }
        log.info("Scheduler poll() finished");
    }

}
